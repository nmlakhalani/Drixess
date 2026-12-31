// Listen for updates from the backend
const events = new EventSource("https://drixess.vercel.app/api/event/"+parent.id);

events.addEventListener("reload", () => {
  // Reload page1.html with a fresh GET request (page2 stays untouched)
  window.location.href = "https://drixess.vercel.app/api/b/"+parent.id;
});
