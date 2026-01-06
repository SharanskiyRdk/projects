window.addEventListener("load", function() {
    const hint = document.getElementById("hintBox");
    if (!hint) return; // если на странице нет подсказки — выходим

    if (!localStorage.getItem("hintShown")) {
        setTimeout(() => hint.classList.add("show"), 1000);
        setTimeout(() => hint.classList.remove("show"), 10000);
        localStorage.setItem("hintShown", "true");
    }
});

function closeHint() {
    const hint = document.getElementById("hintBox");
    hint.classList.remove("show");
}
