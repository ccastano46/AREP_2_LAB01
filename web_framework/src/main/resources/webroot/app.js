/**
 * Client-side JavaScript for the Web Framework demo page.
 * Provides interactive functionality to test REST endpoints.
 */

/**
 * Tests the /App/hello endpoint with the name entered by the user.
 * Sends a GET request and displays the response in the result box.
 */
function testHelloEndpoint() {
    var nameInput = document.getElementById('nameInput');
    var resultBox = document.getElementById('result');
    var name = nameInput.value.trim();

    if (!name) {
        resultBox.textContent = 'Please enter a name first.';
        resultBox.className = 'result-box visible';
        return;
    }

    var url = '/App/hello?name=' + encodeURIComponent(name);

    fetch(url)
        .then(function(response) {
            return response.text();
        })
        .then(function(data) {
            resultBox.textContent = 'Response: ' + data;
            resultBox.className = 'result-box visible';
        })
        .catch(function(error) {
            resultBox.textContent = 'Error: ' + error.message;
            resultBox.className = 'result-box visible';
        });
}

// Allow pressing Enter in the input field to trigger the test
document.addEventListener('DOMContentLoaded', function() {
    var nameInput = document.getElementById('nameInput');
    if (nameInput) {
        nameInput.addEventListener('keypress', function(event) {
            if (event.key === 'Enter') {
                testHelloEndpoint();
            }
        });
    }
});
