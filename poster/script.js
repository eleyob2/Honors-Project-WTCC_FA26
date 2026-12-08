"use strict";

const poster = document.getElementById("poster");
const stage = document.getElementById("stage");
const dialog = document.getElementById("sectionDialog");
const expandedContent = document.getElementById("expandedContent");
const dialogTitle = document.getElementById("dialogTitle");

function fitPoster() {
  const scale = Math.min(
    (stage.clientWidth - 28) / (36 * 96),
    (stage.clientHeight - 28) / (24 * 96)
  );
  poster.style.transform = `translate(-50%, -50%) scale(${Math.max(0.05, scale)})`;
}

function expandCard(card) {
  const copy = card.cloneNode(true);
  copy.classList.remove("interactive");
  copy.classList.add("expanded-card");
  copy.removeAttribute("tabindex");
  copy.removeAttribute("role");
  copy.removeAttribute("aria-label");
  expandedContent.replaceChildren(copy);
  dialogTitle.textContent = card.querySelector("h2").innerText;
  dialog.showModal();
  copy.addEventListener("dblclick", () => dialog.close());
}

document.querySelectorAll(".card.interactive").forEach(card => {
  card.addEventListener("click", () => {
    if (!dialog.open) expandCard(card);
  });
  card.addEventListener("keydown", event => {
    if (event.key === "Enter" || event.key === " ") {
      event.preventDefault();
      expandCard(card);
    }
  });
});

document.getElementById("closeDialog").addEventListener("click", () => dialog.close());
dialog.addEventListener("dblclick", event => {
  if (event.target === dialog) dialog.close();
});
dialog.addEventListener("close", () => expandedContent.replaceChildren());
window.addEventListener("resize", fitPoster);
fitPoster();
