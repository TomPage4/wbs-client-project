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

document.addEventListener('DOMContentLoaded', function () {

    function setupBranch(yesOrNo) {
        const nextSelect = document.getElementById(`${yesOrNo}NextQuestionId`);
        const complexity = document.getElementById(`${yesOrNo}OutcomeComplexity`);
        const explanation = document.getElementById(`${yesOrNo}OutcomeExplanation`);

        if (!nextSelect || !complexity || !explanation) return;

        const disableOutcome = (state) => {
            complexity.disabled = state;
            explanation.disabled = state;
            complexity.classList.toggle('disabled-field', state);
            explanation.classList.toggle('disabled-field', state);
        };

        const disableNext = (state) => {
            nextSelect.disabled = state;
            nextSelect.classList.toggle('disabled-field', state);
        };

        const applyInitialState = () => {
            const hasNext = !!nextSelect.value;
            const hasOutcome =
                !!complexity.value ||
                (explanation.value && explanation.value.trim().length > 0);

            if (hasNext && !hasOutcome) {
                disableOutcome(true);
                disableNext(false);
            } else if (!hasNext && hasOutcome) {
                disableNext(true);
                disableOutcome(false);
            } else {
                disableNext(false);
                disableOutcome(false);
            }
        };

        nextSelect.addEventListener('change', () => {
            if (nextSelect.value) {
                disableOutcome(true);
                complexity.value = "";
                explanation.value = "";
            } else {
                disableOutcome(false);
                applyInitialState();
            }
        });

        const outcomeChanged = () => {
            const anyOutcomeFilled =
                !!complexity.value ||
                (explanation.value && explanation.value.trim().length > 0);

            if (anyOutcomeFilled) {
                disableNext(true);
                nextSelect.value = "";
            } else {
                disableNext(false);
                applyInitialState();
            }
        };

        complexity.addEventListener('change', outcomeChanged);
        explanation.addEventListener('input', outcomeChanged);

        applyInitialState();
    }

    setupBranch('yes');
    setupBranch('no');
});

