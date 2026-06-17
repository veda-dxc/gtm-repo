document.addEventListener("DOMContentLoaded", function () {
    var toggleButtons = document.querySelectorAll("[data-toggle-password]");

    toggleButtons.forEach(function (button) {
        button.addEventListener("click", function () {
            var inputId = button.getAttribute("data-toggle-password");
            var input = document.getElementById(inputId);
            if (!input) {
                return;
            }

            var icon = button.querySelector("i");
            var isPassword = input.getAttribute("type") === "password";
            input.setAttribute("type", isPassword ? "text" : "password");

            if (icon) {
                icon.classList.toggle("fa-eye", !isPassword);
                icon.classList.toggle("fa-eye-slash", isPassword);
            }
        });
    });
});

