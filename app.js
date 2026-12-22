const currency = new Intl.NumberFormat("en-US", {
  style: "currency",
  currency: "USD",
  maximumFractionDigits: 2,
});

const marketElements = {
  price: document.querySelector("#marketPrice"),
  change: document.querySelector("#marketChange"),
  high: document.querySelector("#highPrice"),
  low: document.querySelector("#lowPrice"),
  fiat: document.querySelector("#btcFiat"),
};

async function loadMarketData() {
  try {
    const response = await fetch(
      "https://api.coingecko.com/api/v3/simple/price?ids=bitcoin&vs_currencies=usd&include_24hr_change=true&include_24hr_high=true&include_24hr_low=true",
      { headers: { accept: "application/json" } },
    );
    if (!response.ok) throw new Error("Market data unavailable");

    const data = await response.json();
    const bitcoin = data.bitcoin;
    if (!bitcoin) throw new Error("Bitcoin market data unavailable");

    const change = bitcoin.usd_24h_change ?? 0;
    marketElements.price.textContent = currency.format(bitcoin.usd).replace(".00", "");
    marketElements.change.textContent = `${change >= 0 ? "+" : ""}${change.toFixed(2)}%`;
    marketElements.change.classList.toggle("positive", change >= 0);
    marketElements.change.classList.toggle("negative", change < 0);
    marketElements.high.textContent = currency.format(bitcoin.usd_24h_high ?? bitcoin.usd);
    marketElements.low.textContent = currency.format(bitcoin.usd_24h_low ?? bitcoin.usd);
    marketElements.fiat.textContent = currency.format(bitcoin.usd * 0.28451);
  } catch (error) {
    console.info("Using dashboard market defaults:", error.message);
  }
}

function initializeNavigation() {
  const navLinks = document.querySelectorAll(".nav-list a, .mobile-nav a");

  navLinks.forEach((link) => {
    link.addEventListener("click", () => {
      const target = link.getAttribute("href");
      navLinks.forEach((item) => item.classList.remove("active"));
      document.querySelectorAll(`a[href="${target}"]`).forEach((item) => item.classList.add("active"));
    });
  });
}

function initializeAppInstall() {
  const installButton = document.querySelector("#installButton");
  const installDialog = document.querySelector("#installDialog");
  const installClose = document.querySelector("#installClose");
  const installInstructions = document.querySelector("#installInstructions");
  let deferredPrompt;
  const isInstalled =
    window.matchMedia("(display-mode: standalone)").matches ||
    navigator.standalone === true;

  if (isInstalled) installButton.hidden = true;

  window.addEventListener("beforeinstallprompt", (event) => {
    event.preventDefault();
    deferredPrompt = event;
  });

  window.addEventListener("appinstalled", () => {
    deferredPrompt = null;
    installButton.hidden = true;
    installDialog.close();
  });

  installButton.addEventListener("click", async () => {
    if (deferredPrompt) {
      deferredPrompt.prompt();
      const { outcome } = await deferredPrompt.userChoice;
      deferredPrompt = null;
      if (outcome === "accepted") installButton.hidden = true;
      return;
    }

    installInstructions.textContent =
      /iPhone|iPad|iPod/i.test(navigator.userAgent)
        ? "In Safari, tap the Share button, then choose Add to Home Screen."
        : "Open your browser menu and choose Install app or Add to Home Screen.";
    installDialog.showModal();
  });

  installClose.addEventListener("click", () => installDialog.close());
  installDialog.addEventListener("click", (event) => {
    if (event.target === installDialog) installDialog.close();
  });
}

function initializeChat() {
  const chatButton = document.querySelector("#chatNavButton");
  const chatMobileButton = document.querySelector("#chatMobileButton");
  const chatDialog = document.querySelector("#chatDialog");
  const chatClose = document.querySelector("#chatClose");
  const chatForm = document.querySelector("#chatForm");
  const chatInput = document.querySelector("#chatInput");
  const chatMessages = document.querySelector("#chatMessages");
  const conversation = [];

  chatButton.addEventListener("click", () => chatDialog.showModal());
  chatMobileButton.addEventListener("click", () => chatDialog.showModal());
  chatClose.addEventListener("click", () => chatDialog.close());
  chatDialog.addEventListener("click", (event) => {
    if (event.target === chatDialog) chatDialog.close();
  });

  chatInput.addEventListener("keydown", (event) => {
    if (event.key === "Enter" && !event.shiftKey) {
      event.preventDefault();
      chatForm.requestSubmit();
    }
  });

  chatForm.addEventListener("submit", async (event) => {
    event.preventDefault();
    const content = chatInput.value.trim();
    if (!content) return;

    chatInput.value = "";
    chatInput.disabled = true;
    chatForm.querySelector(".chat-send").disabled = true;

    conversation.push({ role: "user", content });
    const userMessage = document.createElement("div");
    userMessage.className = "chat-message user";
    userMessage.textContent = content;
    chatMessages.append(userMessage);

    const assistantMessage = document.createElement("div");
    assistantMessage.className = "chat-message assistant";
    assistantMessage.textContent = "Thinking...";
    chatMessages.append(assistantMessage);
    chatMessages.scrollTop = chatMessages.scrollHeight;

    try {
      const response = await fetch("/api/chat", {
        method: "POST",
        headers: { "content-type": "application/json" },
        body: JSON.stringify({ messages: conversation }),
      });
      const payload = await response.json();
      if (!response.ok) throw new Error(payload.error || "Chat request failed");
      assistantMessage.textContent = payload.message;
      conversation.push({ role: "assistant", content: payload.message });
    } catch (error) {
      assistantMessage.textContent =
        error.message === "Failed to fetch"
          ? "Chat service is unavailable. Start the server with OPENAI_API_KEY configured."
          : error.message;
      conversation.pop();
    } finally {
      chatInput.disabled = false;
      chatForm.querySelector(".chat-send").disabled = false;
      chatInput.focus();
      chatMessages.scrollTop = chatMessages.scrollHeight;
    }
  });
}

initializeNavigation();
initializeAppInstall();
initializeChat();
loadMarketData();

if ("serviceWorker" in navigator) {
  window.addEventListener("load", () => {
    navigator.serviceWorker.register("./sw.js").catch((error) => {
      console.info("Service worker registration unavailable:", error);
    });
  });
}
