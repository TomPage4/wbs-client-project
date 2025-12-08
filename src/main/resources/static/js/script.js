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


/* NEW USR PAGE*/

document.addEventListener("DOMContentLoaded", () => {

    const form = document.getElementById("userForm");
    if (!form) return;

    form.addEventListener("submit", (e) => {
        let valid = true;

        const fields = form.querySelectorAll("input");
        fields.forEach(field => {
            const errorMsg = field.parentElement.querySelector(".input-error");
            errorMsg.textContent = "";
            field.classList.remove("input-invalid");

            if (field.value.trim() === "") {
                errorMsg.textContent = "This field is required";
                field.classList.add("input-invalid");
                valid = false;
            }
        });

        const email = document.getElementById("email");
        const emailError = email.parentElement.querySelector(".input-error");
        const emailRegex = /^[^\s@]+@[^\s@]+\.[^\s@]+$/;

        if (email.value.trim() !== "" && !emailRegex.test(email.value)) {
            emailError.textContent = "Enter a valid email address";
            email.classList.add("input-invalid");
            valid = false;
        }

        const password = document.getElementById("password");
        const confirm = document.getElementById("confirmPassword");
        const passError = confirm.parentElement.querySelector(".input-error");

        if (password.value !== "" && confirm.value !== "" && password.value !== confirm.value) {
            passError.textContent = "Passwords do not match";
            confirm.classList.add("input-invalid");
            valid = false;
        }

        if (!valid) {
            e.preventDefault();
        }
    });
});

/* MANAGE USERS PAGE */

document.addEventListener('DOMContentLoaded', () => {
    const searchInput = document.getElementById('userSearchInput');
    const sortFieldSelect = document.getElementById('userSortField');
    const sortDirSelect = document.getElementById('userSortDir');
    const table = document.querySelector('.users-table tbody');

    // Cache original rows
    const originalRows = Array.from(table.querySelectorAll('tr'));

    // Normalize string for search
    function normalize(str) {
        return str.toLowerCase();
    }

    // Add a "No results found" row
    const noResultsRow = document.createElement('tr');
    noResultsRow.innerHTML = `<td colspan="6" style="text-align:center;">No results found</td>`;
    noResultsRow.style.display = 'none';

    table.appendChild(noResultsRow);

    function filterAndSortUsers() {
        const searchTerm = normalize(searchInput.value.trim());
        const sortField = sortFieldSelect.value;
        const sortDir = sortDirSelect.value;

        // Filter from cached original rows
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

        // Sort rows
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

        // Update table
        table.innerHTML = '';
        if (filteredRows.length > 0) {
            filteredRows.forEach(row => table.appendChild(row));
            noResultsRow.style.display = 'none';
        } else {
            table.appendChild(noResultsRow);
            noResultsRow.style.display = '';
        }
    }

    // Attach event listeners
    searchInput.addEventListener('input', filterAndSortUsers);
    sortFieldSelect.addEventListener('change', filterAndSortUsers);
    sortDirSelect.addEventListener('change', filterAndSortUsers);
});
