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

initializeNavigation();
loadMarketData();
