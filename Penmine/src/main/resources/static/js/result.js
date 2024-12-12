function result(n) {
    $.ajax({
        url: '/novel/result',
        type: 'GET',
        data: { n : n},
        success: function(response) {
            $('#result-container').html(response);
        },
        error: function(xhr, status, error) {
            console.error('Error loading novels:', error);
        }
    });
}