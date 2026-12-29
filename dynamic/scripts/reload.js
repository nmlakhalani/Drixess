// Listen for updates from the backend
const events = new EventSource("/events");

events.addEventListener("reload", () => {
  // Reload page1.html with a fresh GET request (page2 stays untouched)
  window.location.href = "/page1.html";
});
