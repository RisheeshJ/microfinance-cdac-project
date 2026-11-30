// Name suggestions for the customer search box.
// Each time you type, we ask the server (which searches a Trie) for matching names
// and put them into the <datalist>, which the browser shows as a drop-down.
(function () {
    var box = document.getElementById('keyword');
    var list = document.getElementById('nameSuggestions');
    if (!box || !list) return;

    box.addEventListener('input', function () {
        var text = box.value.trim();
        if (text.length < 1) {
            list.innerHTML = '';
            return;
        }
        fetch('/customers/suggest?q=' + encodeURIComponent(text))
            .then(function (response) { return response.json(); })
            .then(function (names) {
                list.innerHTML = '';
                names.forEach(function (name) {
                    var option = document.createElement('option');
                    option.value = name;
                    list.appendChild(option);
                });
            });
    });
})();
