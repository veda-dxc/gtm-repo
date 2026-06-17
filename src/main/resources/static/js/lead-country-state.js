document.addEventListener('DOMContentLoaded', function () {
    const countryInput = document.getElementById('countryInput');
    const stateSelect = document.getElementById('stateSelect');
    const datalistId = 'countryOptions';

    if (!countryInput) return;
    countryInput.setAttribute('list', datalistId);

    let timer;

    countryInput.addEventListener('input', function () {
        const value = countryInput.value.trim();
        if (value.length < 3) {
            clearStates();
            return;
        }

        clearTimeout(timer);
        timer = setTimeout(() => {
            fetch(`/api/geo/countries?query=${encodeURIComponent(value)}`)
                .then(r => r.ok ? r.json() : [])
                .then(countries => {
                    let datalist = document.getElementById(datalistId);
                    if (!datalist) {
                        datalist = document.createElement('datalist');
                        datalist.id = datalistId;
                        document.body.appendChild(datalist);
                    }
                    datalist.innerHTML = '';
                    (countries || []).forEach(name => {
                        const option = document.createElement('option');
                        option.value = name;
                        datalist.appendChild(option);
                    });
                })
                .catch(() => {});
        }, 250);
    });

    countryInput.addEventListener('change', loadStates);
    countryInput.addEventListener('blur', loadStates);

    function loadStates() {
        const country = countryInput.value.trim();
        if (!country) {
            clearStates();
            return;
        }

        fetch(`/api/geo/states?country=${encodeURIComponent(country)}`)
            .then(r => r.ok ? r.json() : [])
            .then(states => {
                stateSelect.innerHTML = '';
                const first = document.createElement('option');
                first.value = '';
                first.textContent = states && states.length ? 'Select state' : 'No state data available';
                stateSelect.appendChild(first);

                (states || []).forEach(state => {
                    const option = document.createElement('option');
                    option.value = state;
                    option.textContent = state;
                    stateSelect.appendChild(option);
                });

                stateSelect.disabled = false;
            })
            .catch(() => {
                clearStates();
            });
    }

    function clearStates() {
        if (!stateSelect) return;
        stateSelect.innerHTML = '<option value="">Select state after country</option>';
        stateSelect.disabled = true;
    }
});
