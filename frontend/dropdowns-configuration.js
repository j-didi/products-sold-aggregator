const commonConfig = (placeholderText) => ({
    searchField: ['text'],
    placeholder: placeholderText,
    allowEmptyOption: false,
    onFocus: function() {
        this.control.querySelectorAll('.item').forEach(item => item.style.display = 'none');
        this.control.querySelector('input').placeholder = '';
    },
    onType: function() {
        this.control.querySelectorAll('.item').forEach(item => item.style.display = 'none');
    },
    onBlur: function() {
        this.control.querySelectorAll('.item').forEach(item => item.style.display = '');
        this.control.querySelector('input').placeholder = placeholderText;
    }
});

new TomSelect('#product-select', commonConfig("Select a Product"));
new TomSelect('#sort-selector', commonConfig("Order By"));

document.getElementById('filterForm').addEventListener('submit', function(e) {
    e.preventDefault();
    console.log("Generating data...");
});