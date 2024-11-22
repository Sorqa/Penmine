let currentSubCategoryUID = ''; // 전역 변수로 현재 선택된 카테고리를 저장
let savedScrollY = 0;
function changeCategory(subCategoryUID) {
    currentSubCategoryUID = subCategoryUID; // 카테고리 변경 시 값을 저장
    $.ajax({
        url: '/novel/list/genre',
        type: 'GET',
        data: { sub_category_uid: subCategoryUID },
        success: function(response) {
            $('#novel-container').html(response);
        },
        error: function(xhr, status, error) {
            console.error('Error loading novels:', error);
        }
    });
}

function showOverlay() {
    document.getElementById('genresorting').style.display = 'block';
    loadSettingHTML();
}

function hideOverlay() {
    document.getElementById('genresorting').style.display = 'none';
}

function loadSettingHTML() {
    $.get("/novel/order", { sub_category_uid: currentSubCategoryUID }, function(response) { // 정렬을 위한 요청에 카테고리 값을 추가
        $("#sort").html(response);
    }).fail(function(xhr) {
        console.error("Error loading sort.html: " + xhr.status);
    });
}

function loadSummary(nv_id){
    alert('프리뷰'+nv_id);
    savedScrollY = window.scrollY;
    console.log('스크롤  '+savedScrollY);
    $.ajax({
        url: '/novel/getNovelPreview',
        type: 'GET',
        data: { nvId: nv_id },
        success: function(response) {

            document.getElementById('book-preview-content').style.display = 'block';
            document.querySelector('.overlay').style.display = 'block';

            $('#book-preview-content').html(response);
            window.scrollTo(0, savedScrollY);
        },
        error: function(xhr, status, error) {
            console.error('Error loading novels:', error);
        }
    });
}

function hidePreview(event){
    event.stopPropagation();
    document.getElementById('book-preview-content').style.display = 'none';
    document.querySelector('.overlay').style.display = 'none';
    setTimeout(() => {
        window.scrollTo(0, savedScrollY); // 저장된 스크롤 위치로 복원
        console.log('스크롤2  '+savedScrollY);
    }, 0);
}