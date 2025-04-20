package com.hatchways.spendingapp.service;

import com.hatchways.spendingapp.model.Conversion;
import com.hatchways.spendingapp.model.Transaction;
import com.hatchways.spendingapp.repository.TransactionRepository;
import com.hatchways.spendingapp.repository.ConversionRepository;
import com.hatchways.spendingapp.util.DateRange;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.*;
import org.springframework.stereotype.Service;

@Service
public class SpendingServiceImplementation implements SpendingService {

  private final TransactionRepository transactionRepository;
  private final DateRange rangeResolver;
  private final ConversionRepository conversionRepository;

  public SpendingServiceImplementation(
    TransactionRepository transactionRepository,
    DateRange rangeResolver,
    ConversionRepository conversionRepository
  ) {
    this.transactionRepository = transactionRepository;
    this.rangeResolver = rangeResolver;
    this.conversionRepository = conversionRepository;
  }

  public List<Map<String, Object>> getSpendingData(int range, String frame, String currency) {
    String[] dateRange = rangeResolver.resolveDateRange(frame, range);

    List<Transaction> transactions = transactionRepository.getTransactionsForRange(
      dateRange[0],
      dateRange[1]
    );

    Map<String, Float> totalAmountMap = new HashMap<>();

    transactions.forEach(transaction -> {
    	LocalDate txDate = transaction.getDate();
    	String dateString;

    	if (frame.equalsIgnoreCase("monthly")) {
    	  dateString = txDate.getYear() + "-" + String.format("%02d", txDate.getMonthValue());
    	} else if (frame.equalsIgnoreCase("yearly")) {
    	  dateString = String.valueOf(txDate.getYear());
    	} else {
    		dateString = txDate.toString();
    	}
    	
    	 float convertedAmount = convertCurrency(
                 transaction.getAmount(),
                 transaction.getCurrency(),
                 currency
         );

         totalAmountMap.merge(dateString, convertedAmount, Float::sum);

    });

    List<Map<String, Object>> formattedSpendingData = new ArrayList<>();

    for (String date : totalAmountMap.keySet()) {
      Map<String, Object> tmpMap = new HashMap<>();
      tmpMap.put("totalAmount", totalAmountMap.get(date));
      if (frame.equalsIgnoreCase("monthly")) {
    	    tmpMap.put("startDate", date + "-01T00:00"); // start of the month
    	} else if (frame.equalsIgnoreCase("yearly")) {
    	    tmpMap.put("startDate", date + "-01-01T00:00"); // start of the year
    	} else {
    	    tmpMap.put("startDate", LocalDate.parse(date).atStartOfDay().toString());
    	}
      formattedSpendingData.add(tmpMap);
    }

    formattedSpendingData.sort(
      Comparator.comparing(o -> LocalDateTime.parse((String) o.get("startDate"))
      )
    );

    return formattedSpendingData;
  }
  
  private float convertCurrency(float amount, String fromCurrency, String toCurrency) {
	    if (fromCurrency.equalsIgnoreCase(toCurrency)) {
	        return amount;
	    }

	    Conversion conversion = conversionRepository.findByFromAndTo(fromCurrency, toCurrency);
	    if (conversion != null) {
	        return amount * conversion.getRate();
	    } else {
	        return amount;
	    }
	}


}
