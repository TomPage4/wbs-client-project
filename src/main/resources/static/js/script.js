// Restart confirmation popup + multiselect toggle
document.addEventListener('DOMContentLoaded', function () {

    // --- Restart Confirmation ---
    const restartForms = document.querySelectorAll('.restart-form');

    restartForms.forEach(form => {
        form.addEventListener('submit', function (event) {
            const confirmed = confirm("Are you sure you want to restart the questionnaire? You will lose all progress so far.");
            if (!confirmed) {
                event.preventDefault(); // Stop form from submitting
            }
        });
    });

    // --- Multiselect Toggle / Close ---
    document.addEventListener('click', function (e) {
        const toggle = e.target.closest('.filter-multiselect-toggle');

        if (toggle) {
            const targetId = toggle.getAttribute('data-target');
            const panel = document.getElementById(targetId);

            if (!panel) return;

            document.querySelectorAll('.filter-multiselect-panel.is-open')
                .forEach(p => {
                    if (p !== panel) {
                        p.classList.remove('is-open');
                    }
                });

            panel.classList.toggle('is-open');
            return;
        }

        document.querySelectorAll('.filter-multiselect-panel.is-open')
            .forEach(p => {
                if (!p.contains(e.target)) {
                    p.classList.remove('is-open');
                }
            });
    });
});
