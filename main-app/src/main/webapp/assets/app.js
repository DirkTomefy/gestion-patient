(function () {
    "use strict";

    var racine = document.documentElement;

    document.querySelectorAll("[data-dfw-theme]").forEach(function (bouton) {
        bouton.addEventListener("click", function () {
            var theme = racine.getAttribute("data-bs-theme") === "dark" ? "light" : "dark";
            racine.setAttribute("data-bs-theme", theme);
            localStorage.setItem("theme", theme);
        });
    });

    var modal = document.getElementById("dfw-confirmation");
    if (modal) {
        modal.addEventListener("show.bs.modal", function (e) {
            var d = e.relatedTarget.dataset;
            var form = modal.querySelector("[data-dfw-form]");
            var champ = modal.querySelector("[data-dfw-champ]");
            var valider = modal.querySelector("[data-dfw-valider]");
            form.action = d.dfwAction;
            champ.name = d.dfwChamp;
            champ.value = d.dfwValeur;
            modal.querySelector("[data-dfw-message]").textContent = d.dfwMessage;
            modal.querySelector(".modal-title").textContent = d.dfwLibelle + " ?";
            valider.innerHTML = e.relatedTarget.innerHTML.indexOf("<span>") >= 0
                ? e.relatedTarget.innerHTML
                : e.relatedTarget.innerHTML + "<span>" + d.dfwLibelle + "</span>";
        });
    }
})();
