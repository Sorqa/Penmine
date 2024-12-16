function loadNovels(subCategoryUID, orderBy) {
    $.ajax({
        url: '/novel/list/genre',  // URL to load filtered novel list
        type: 'GET',
        data: {
            sub_category_uid: subCategoryUID,  // Pass the sub_category_uid
            orderBy: orderBy  // Pass the selected orderby value
        },
        success: function(response) {
            $('#novel-container').html(response);  // Update novel container with the new content
        },
        error: function(xhr, status, error) {
            console.error('Error loading novels:', error);
        }
    });
}