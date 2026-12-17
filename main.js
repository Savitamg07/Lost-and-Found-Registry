document.addEventListener("DOMContentLoaded", function () {
    const toggle = document.getElementById("navToggle");
    const links = document.getElementById("navLinks");
    if (toggle && links) {
        toggle.addEventListener("click", function () {
            links.classList.toggle("open");
        });
    }

    // Confirm password validation on registration forms
    const regForm = document.querySelector("form[data-validate-password='true']");
    if (regForm) {
        regForm.addEventListener("submit", function (e) {
            const pass = regForm.querySelector("input[name='password']");
            const confirm = regForm.querySelector("input[name='confirmPassword']");
            if (pass && confirm && pass.value !== confirm.value) {
                e.preventDefault();
                alert("Password and Confirm Password do not match.");
                confirm.focus();
            }
        });
    }
});
