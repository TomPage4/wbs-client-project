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
