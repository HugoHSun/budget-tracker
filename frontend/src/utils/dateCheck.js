/**
 * Checks if a given date is in the same calendar year as today.
 *
 * @param {Date} date The date to check.
 * @returns {boolean} True if the date is in the same year, false otherwise.
 */
export function isSameYear(date) {
  const today = new Date();
  return today.getFullYear() === date.getFullYear();
}

/**
 * Checks if a given date is in the same calendar month and year as today.
 *
 * @param {Date} date The date to check.
 * @returns {boolean} True if the date is in the same month, false otherwise.
 */
export function isSameMonth(date) {
  const today = new Date();
  // Compare both the year and the month to ensure they are in the same month of the same year.
  return today.getFullYear() === date.getFullYear() && today.getMonth() === date.getMonth();
}

/**
 * Checks if a given date is in the same week as today.
 * The week is defined as starting on Monday.
 *
 * @param {Date} date The date to check.
 * @returns {boolean} True if the date is in the same week, false otherwise.
 */
export function isSameWeek(date) {
  const today = new Date();
  
  // Create copies to avoid modifying the original Date objects.
  const todayStartOfWeek = new Date(today);
  const dateStartOfWeek = new Date(date);

  // Get the day of the week, with Monday as day 0 and Sunday as day 6.
  // JavaScript's getDay() returns 0 for Sunday and 1 for Monday.
  const getNormalizedDay = (d) => (d.getDay() === 0 ? 6 : d.getDay() - 1);

  // Calculate the difference in days to get to the start of the week (Monday).
  const diffToday = getNormalizedDay(todayStartOfWeek);
  const diffDate = getNormalizedDay(dateStartOfWeek);

  // Set both dates to the start of their respective weeks (Monday).
  todayStartOfWeek.setDate(todayStartOfWeek.getDate() - diffToday);
  dateStartOfWeek.setDate(dateStartOfWeek.getDate() - diffDate);

  // Now, compare the two "start of week" dates.
  return (
    todayStartOfWeek.getFullYear() === dateStartOfWeek.getFullYear() &&
    todayStartOfWeek.getMonth() === dateStartOfWeek.getMonth() &&
    todayStartOfWeek.getDate() === dateStartOfWeek.getDate()
  );
}