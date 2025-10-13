export function filterExpensesByYearMonth(transactions, yearMonth) {
  const selectedMonthDate = new Date(`${yearMonth}-01`);

  const monthlyExpenses = transactions?.filter(txn => {
    const txnDate = new Date(txn.date);
    return txnDate.getMonth() === selectedMonthDate.getMonth() && txnDate.getFullYear() === selectedMonthDate.getFullYear();
  });

  return monthlyExpenses;
}