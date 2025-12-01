// Restart confirmation popup
document.addEventListener('DOMContentLoaded', function () {
    const restartForms = document.querySelectorAll('.restart-form');

    restartForms.forEach(form => {
        form.addEventListener('submit', function (event) {
            const confirmed = confirm("Are you sure you want to restart the questionnaire? You will lose all progress so far.");
            if (!confirmed) {
                event.preventDefault(); // Stop form from submitting
            }
        });
    });
});