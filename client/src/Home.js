import React, { useEffect, useState, useMemo } from "react";
import {
  LineChart,
  CartesianGrid,
  Tooltip,
  XAxis,
  YAxis,
  Line,
  ResponsiveContainer,
} from "recharts";

import axios from "axios";

function Home() {
  const [spendings, setSpendings] = useState([]);
  const [frame, setFrame] = useState("daily");
  const [range, setRange] = useState(1);
  const [currency, setCurrency] = useState("CAD");
  const [currencies, setCurrencies] = useState([]);


// Fetch available currencies
  const fetchCurrencies = async () => {
    try {
      const { data } = await axios.get(`/api/currencies`);
      setCurrencies(data);
    } catch (error) {
      console.error(error);
    }
  };


  const fetchChartData = async () => {
    try {
      const { data } = await axios.get(`/api/spendings`, {
        params: { frame, range, currency },
      });
      setSpendings(data.spendings);
    } catch (error) {
      console.error("Error fetching spendings:", error);
    }
  };

  const formattedTransactions = useMemo(
    () =>
      spendings.map((t) => ({
        totalAmount: t.totalAmount,
        date: new Date(t.startDate).toDateString(),
      })),
    [spendings]
  );

  useEffect(() => {
    fetchChartData();
  }, [frame, range, currency]);

  useEffect(() => {
    fetchCurrencies();
  }, []);

   return (
    <>
      <h1 style={{ textAlign: "center" }}>Welcome to My Spending App</h1>

      <div style={{ display: "flex", justifyContent: "center", margin: "20px" }}>
        
        <select value={frame} onChange={(e) => setFrame(e.target.value)} style={{ marginRight: "10px" }}>
          <option value="daily">Daily</option>
          <option value="monthly">Monthly</option>
          <option value="yearly">Yearly</option>
        </select>

        <select value={range} onChange={(e) => setRange(Number(e.target.value))} style={{ marginRight: "10px" }}>
          {[1, 2, 3, 4, 5, 6].map((r) => (
            <option key={r} value={r}>
              {r}
            </option>
          ))}
        </select>

        <select value={currency} onChange={(e) => setCurrency(e.target.value)}>
          {currencies.map((cur) => (
            <option key={cur.currency} value={cur.currency}>
              {cur.currency} ({cur.symbol})
            </option>
          ))}
        </select>
      </div>

      <ResponsiveContainer width="100%" height={400}>
        <LineChart
          data={formattedTransactions}
          margin={{ top: 30, right: 50, left: 50, bottom: 5 }}
        >
          <CartesianGrid strokeDasharray="3 3" />
          <XAxis dataKey="date" />
          <YAxis dataKey="totalAmount" />
          <Tooltip />
          <Line type="monotone" dataKey="totalAmount" stroke="#8884d8" activeDot={{ r: 8 }} />
        </LineChart>
      </ResponsiveContainer>
    </>
  );
}

export default Home;
