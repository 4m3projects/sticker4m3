"use strict";
const cards = [...document.querySelectorAll("[data-sticker]")];
const search = document.querySelector("#sticker-search");
const category = document.querySelector("#sticker-category");
const controls = document.querySelector(".gallery-controls");
const more = document.querySelector(".load-more");
const status = document.querySelector(".results-status");
const empty = document.querySelector(".no-results");
const normalize = value => value.normalize("NFD").replace(/\p{Diacritic}/gu, "").toLocaleLowerCase("de").replaceAll("ß", "ss");
const aliases = {1:"warten sanduhr",2:"warten geduld",5:"kuss liebe",9:"mude schlafen",13:"feiern geburtstag",14:"feuer begeisterung",17:"kuscheln liebe",18:"umarmung liebe",21:"liebe",35:"peace frieden",36:"rock musik",41:"bitte danke beten gebet",44:"idee denken",45:"party feiern geburtstag",46:"haus zuhause hamsterhaus",50:"arzt medizin",51:"labor wissenschaft",52:"computer laptop arbeit",53:"fussball sport",54:"urlaub camping",55:"schiff boot urlaub",56:"sonne sommer",57:"kaffee coffee morgen",58:"schlafen nacht",59:"keks snack essen",60:"kokos essen",61:"banane essen",62:"kerne essen sonnenblume",63:"schaf tier",64:"schmetterling tier",65:"raupe tier",66:"konig krone",67:"prinz krone",68:"prinzessin krone"};
let limit = 24;
function stop(card) {
  const image = card.querySelector(".sticker-animation");
  image.hidden = true;
  image.removeAttribute("src");
  card.querySelector(".sticker-poster").hidden = false;
  const button = card.querySelector("[data-play]");
  button.textContent = "Abspielen";
  button.setAttribute("aria-pressed", "false");
  button.setAttribute("aria-label", "Animation abspielen: " + card.querySelector("h3").textContent.trim());
}
function render() {
  const query = normalize(search.value.trim());
  let matches = 0;
  cards.forEach(card => {
    const text = normalize(card.dataset.search + " " + (aliases[card.dataset.sticker] || ""));
    const match = (!category.value || card.dataset.category === category.value) && (!query || text.includes(query));
    const visible = match && matches++ < limit;
    card.hidden = !visible;
    if(!visible && card.querySelector("[data-play]").getAttribute("aria-pressed") === "true") stop(card);
  });
  status.textContent = Math.min(matches, limit) + " von " + matches + " Stickern angezeigt";
  empty.hidden = matches !== 0;
  more.hidden = matches <= limit;
}
if(controls && cards.length) {
  controls.hidden = false;
  cards.forEach(card => {
    const button = card.querySelector("[data-play]");
    button.hidden = false;
    button.addEventListener("click", () => {
      const playing = button.getAttribute("aria-pressed") === "true";
      cards.forEach(other => {if(other.querySelector("[data-play]").getAttribute("aria-pressed") === "true") stop(other);});
      if(playing) return;
      const image = card.querySelector(".sticker-animation");
      image.src = image.dataset.src;
      image.hidden = false;
      card.querySelector(".sticker-poster").hidden = true;
      button.textContent = "Stoppen";
      button.setAttribute("aria-pressed", "true");
      button.setAttribute("aria-label", "Animation stoppen: " + card.querySelector("h3").textContent.trim());
    });
  });
  const filter = () => {limit = 24; render();};
  search.addEventListener("input", filter);
  category.addEventListener("change", filter);
  more.addEventListener("click", () => {
    const before = new Set(cards.filter(card => !card.hidden));
    limit += 24;
    render();
    cards.find(card => !card.hidden && !before.has(card))?.querySelector("[data-play]").focus();
  });
  document.querySelectorAll("[data-background]").forEach(button => button.addEventListener("click", () => {
    document.body.dataset.previewBackground = button.dataset.background;
    document.querySelectorAll("[data-background]").forEach(item => item.setAttribute("aria-pressed", String(item === button)));
  }));
  render();
}
