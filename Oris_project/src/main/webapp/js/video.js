window.addEventListener("load", function() {
    const hint = document.getElementById("hintBox");
    setTimeout(() => hint.classList.add("show"), 1000);
    setTimeout(() => hint.classList.remove("show"), 10000);
});

function closeHint() {
    const hint = document.getElementById("hintBox");
    hint.classList.remove("show");
}