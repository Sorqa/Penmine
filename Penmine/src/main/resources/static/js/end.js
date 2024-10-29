
let currentStore = ""; // 전체 또는 완결에 따른 상태를 저장하는 변수
$(document).ready(function() {
    // 페이지 로드 시 초기값에 따라 sub-container 표시
    var initialN = '[[${n}]]'; // 서버에서 값을 받아오는 부분
    console.log("Initial n value:");
    $('.sub-container').hide(); // 모든 sub-container 숨기기
    $('#sub-container-' + initialN).show(); // 초기값에 해당하는 sub-container 표시

});

function loadList(type) {
    $.ajax({
        url: '/novel/finishbook',
        type: 'GET',
        data: { orderby: type },
        success: function(data) {
            $('.sub-container').hide();
            $('#sub-container-1').show(); // sub-container-3 보이기
            updateNovelList(data.novels);
        },
        error: function(error) {
            console.error("Error loading data: ", error);
        }
    });
}

function endList() {
    $.ajax({
        url: '/novel/endlist',
        type: 'GET',
        success: function(data) {
            $('.sub-container').hide();
            $('#sub-container-2').show(); // sub-container-3 보이기
            updateNovelList(data.novels);
        },
        error: function(error) {
            console.error("Error loading data: ", error);
        }
    });
}
function redatelist() {
    $.ajax({
        url: '/novel/redatelist',
        type: 'GET',
        success: function(data) {
            $('.sub-container').hide();
            $('#sub-container-2').show(); // sub-container-3 보이기
            updateNovelList(data.novels);
        },
        error: function(error) {
            console.error("Error loading data: ", error);
        }
    });
}

function bestList(type,store) {
    if (store === 'all') {
        currentStore = '';
        store = '';
    } else {
        currentStore = store; // store 값이 변경되면 currentStore 업데이트
    }

    $.ajax({
        url: '/novel/bestbook',
        type: 'GET',
        data: {
            orderby: type,
            store : store
        },
        success: function(data) {
            $('.sub-container').hide();
            $('#sub-container-3').show();

            updateNovelList(data.novels);
        },
        error: function(error) {
            console.error("Error loading data: ", error);
        }
    });
}


function updateNovelList(data) {
    // 기존의 소설 목록을 비우고 새로운 목록으로 업데이트합니다.
    $('#novels').empty();
    data.forEach(nv => {
        $('#novels').append(`
                <div class="novel-card">
                    <img src="/img/cover/${nv.cover_path}" alt="커버 이미지">
                    <div class="novel-title">
                        <a href="/novel/detail/${nv.nv_id}">${nv.nv_title}</a>
                    </div>
                    <div class="novel-author">${nv.nickname}</div>
                    <div class="stats">
                        <div>
                            <button class="icon-button subscribe-btn" data-id="${nv.nv_id}" data-subscribed="${nv.isSubscribed}">
                                <i class="${nv.isSubscribed == 1 ? 'fas fa-star' : 'far fa-star'}"></i>
                            </button>
                            <span class="count">${nv.subscribeCount}</span>
                        </div>
                        <div>
                            <i class="far fa-user icon-button"></i>
                            <span class="count">${nv.totalViews}</span>
                        </div>
                        <div>
                            <i class="far fa-heart icon-button"></i>
                            <span class="count">${nv.likeCount}</span>
                        </div>
                        <div>
                            <i class="far fa-comment icon-button"></i>
                            <span class="count">${nv.commentCount}</span>
                        </div>
                        <div>
                            <i class="fa-regular fa-thumbs-up icon-button"></i>
                            <span class="count">${nv.totalRating}</span>
                        </div>
                    </div>
                </div>
            `);
    });

}

function updateTabStyle(selectedTab) {
    // 모든 탭에서 클래스 초기화
    $('.chip-menu ul li').removeClass('active');

    // 현재 선택된 탭에 대해 스타일 적용
    $('.chip-menu ul li:contains(' + selectedTab + ')').addClass('active');
}