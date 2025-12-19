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

document.addEventListener("DOMContentLoaded", () => {

    const form = document.getElementById("userForm");
    if (!form) return;

    form.addEventListener("submit", (e) => {
        let valid = true;

        const fields = form.querySelectorAll("input");
        fields.forEach(field => {
            const errorMsg = field.parentElement.querySelector(".input-error");
            if (errorMsg) {
                errorMsg.textContent = "";
            }
            field.classList.remove("input-invalid");

            if (field.value.trim() === "") {
                if (errorMsg) {
                    errorMsg.textContent = "This field is required";
                }
                field.classList.add("input-invalid");
                valid = false;
            }
        });

        const email = document.getElementById("email");
        if (email) {
            const emailError = email.parentElement.querySelector(".input-error");
            const emailRegex = /^[^\s@]+@[^\s@]+\.[^\s@]+$/;

            if (email.value.trim() !== "" && !emailRegex.test(email.value)) {
                if (emailError) {
                    emailError.textContent = "Enter a valid email address";
                }
                email.classList.add("input-invalid");
                valid = false;
            }
        }

        const password = document.getElementById("password");
        const confirm = document.getElementById("confirmPassword");
        if (password && confirm) {
            const passError = confirm.parentElement.querySelector(".input-error");

            if (password.value !== "" && confirm.value !== "" && password.value !== confirm.value) {
                if (passError) {
                    passError.textContent = "Passwords do not match";
                }
                confirm.classList.add("input-invalid");
                valid = false;
            }
        }

        if (!valid) {
            e.preventDefault();
        }
    });
});

document.addEventListener('DOMContentLoaded', () => {
    const searchInput = document.getElementById('userSearchInput');
    const sortFieldSelect = document.getElementById('userSortField');
    const sortDirSelect = document.getElementById('userSortDir');
    const table = document.querySelector('.users-table tbody');

    if (!searchInput || !sortFieldSelect || !sortDirSelect || !table) {
        return;
    }

    const originalRows = Array.from(table.querySelectorAll('tr'));

    function normalize(str) {
        return str.toLowerCase();
    }

    const noResultsRow = document.createElement('tr');
    noResultsRow.innerHTML = `<td colspan="6" style="text-align:center;">No results found</td>`;
    noResultsRow.style.display = 'none';

    table.appendChild(noResultsRow);

    function filterAndSortUsers() {
        const searchTerm = normalize(searchInput.value.trim());
        const sortField = sortFieldSelect.value;
        const sortDir = sortDirSelect.value;

        let filteredRows = originalRows.filter(row => {
            const cells = row.querySelectorAll('td');
            const id = normalize(cells[0].textContent);
            const firstName = normalize(cells[1].textContent);
            const lastName = normalize(cells[2].textContent);
            const email = normalize(cells[3].textContent);

            return id.includes(searchTerm) ||
                firstName.includes(searchTerm) ||
                lastName.includes(searchTerm) ||
                email.includes(searchTerm);
        });

        if (sortField) {
            filteredRows.sort((a, b) => {
                const cellsA = a.querySelectorAll('td');
                const cellsB = b.querySelectorAll('td');

                let valA, valB;

                switch (sortField) {
                    case 'id':
                        valA = parseInt(cellsA[0].textContent);
                        valB = parseInt(cellsB[0].textContent);
                        break;
                    case 'firstName':
                        valA = cellsA[1].textContent.toLowerCase();
                        valB = cellsB[1].textContent.toLowerCase();
                        break;
                    case 'lastName':
                        valA = cellsA[2].textContent.toLowerCase();
                        valB = cellsB[2].textContent.toLowerCase();
                        break;
                    case 'updatedAt':
                        valA = new Date(cellsA[4].textContent.split('/').reverse().join('-'));
                        valB = new Date(cellsB[4].textContent.split('/').reverse().join('-'));
                        break;
                    default:
                        valA = '';
                        valB = '';
                }

                if (valA < valB) return sortDir === 'asc' ? -1 : 1;
                if (valA > valB) return sortDir === 'asc' ? 1 : -1;
                return 0;
            });
        }

        table.innerHTML = '';
        if (filteredRows.length > 0) {
            filteredRows.forEach(row => table.appendChild(row));
            noResultsRow.style.display = 'none';
        } else {
            table.appendChild(noResultsRow);
            noResultsRow.style.display = '';
        }
    }

    searchInput.addEventListener('input', filterAndSortUsers);
    sortFieldSelect.addEventListener('change', filterAndSortUsers);
    sortDirSelect.addEventListener('change', filterAndSortUsers);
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


(function () {
    function initPdfPrintButton() {
        const btn = document.querySelector(".print-btn");
        const frame = document.getElementById("printFrame");

        if (!btn || !frame) return;

        btn.addEventListener("click", function () {
            const submissionId = btn.getAttribute("data-submission-id");
            if (!submissionId) return;

            const isAdminPage = window.location.pathname.startsWith("/admin/");
            const pdfUrl = isAdminPage
                ? `/admin/submissions/${submissionId}/pdf?t=${Date.now()}`
                : `/submissions/${submissionId}/pdf?t=${Date.now()}`;

            frame.onload = function () {
                try {
                    frame.contentWindow.focus();
                    frame.contentWindow.print();
                } catch (e) {
                    window.location.href = pdfUrl;
                } finally {
                    frame.onload = null;
                }
            };

            frame.src = pdfUrl;
        });
    }

    if (document.readyState === "loading") {
        document.addEventListener("DOMContentLoaded", initPdfPrintButton);
    } else {
        initPdfPrintButton();
    }
})();


document.addEventListener("DOMContentLoaded", () => {
    const infoIcons = document.querySelectorAll(".info-icon");

    infoIcons.forEach(infoIcon => {
        const infoPanel = infoIcon.closest(".question-body")
            ?.querySelector(".info-panel");

        if (!infoPanel) return;

        const closeBtn = infoPanel.querySelector(".info-close");

        infoIcon.addEventListener("click", () => {
            infoPanel.classList.add("is-open");
        });

        if (closeBtn) {
            closeBtn.addEventListener("click", () => {
                infoPanel.classList.remove("is-open");
            });
        }
    });
});
