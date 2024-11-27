
function showOverlay() {
    document.getElementById('sendForm').style.display = 'block';
    loadSettingHTML();
    // "쪽지 보내기" 링크 숨기기
    const sendLink = document.querySelector('.dropdown-content a'); // "쪽지 보내기" 링크를 선택
    if (sendLink) {
        sendLink.style.display = 'none'; // 링크 숨기기
    }
}

function hideOverlay() {
    document.getElementById('sendForm').style.display = 'none';
}

function loadSettingHTML() {
    const receiver = document.getElementById('writer').innerText; // 또는 textContent
    console.log(receiver);
    $.get("/message/write", { receiver: receiver }, function(response) { // 정렬을 위한 요청에 카테고리 값을 추가
        $("#send").html(response);
    }).fail(function(xhr) {
        console.error("Error loading senderForm.html: " + xhr.status);
    });
}

function novelList() {
    console.log("소설목록이 선택되었습니다.");
    const button = document.querySelector('.subscribe-btn'); // 버튼 선택
    const nv_id = button.getAttribute('data-id'); // data-id 속성에서 값 가져오기
    location.href = '/novel/detail/' + nv_id;
}

function anotherNovel() {
    const nickname = document.getElementById('writer').getAttribute('data-nickname');
    const button = document.querySelector('.subscribe-btn'); // 버튼 선택
    const nvid = button.getAttribute('data-id'); // data-id 속성에서 값 가져오기
    $.ajax({
        url: '/novel/anotherNovels',
        method: 'POST',
        data: {
            nickname: nickname,
            nvid: nvid
        },
        success: function (response) {

            $('#content').empty();
            if(response.length > 0){
                console.log(response);

                response.forEach(nv => {
                    $('#content').append(`
      <div class="card-container">
        <div class="novel-card">
           <div class="group">
            <div class="novel-title">
               <a href="/novel/detail/${nv.nv_id}">${nv.nv_title}&nbsp;&nbsp;|</a>
            </div>
            <div class="novel-author">${nv.nickname}</div>
          </div>
            <div class="novel-desc">${nv.nv_desc}</div>
            <div class="stats2">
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

             <img src="/img/cover/${nv.cover_path}" alt="커버 이미지" class="novel-image">
        </div>
        <br>
      </div>
        `);
                });
            } else {
                $('#content').append('<p>다른 작품이 없습니다.</p>');
            }
        },
        error: function (xhr, status, err) {
            alert('실패했습니다.');
        }
    });

}



function bookmark() {
    const button = document.querySelector('.subscribe-btn'); // 버튼 선택
    const nvid = button.getAttribute('data-id'); // data-id 속성에서 값 가져오기
    const novelTitle = document.querySelector('.novel-details h1').textContent;
    $.ajax({
        url: '/getBookMark',
        method: 'POST',
        data: {
            nvid: nvid,
        },
        success: function (response) {
            $('#content').empty();
            if(response.length > 0){
                console.log(response);
                response.forEach(epMap => {
                    const dateOnly = epMap.see.split('T')[0]; // 날짜 부분만 추출
                    const formattedDate = dateOnly.substring(2, 4) + '.' + dateOnly.substring(5, 7) + '.' + dateOnly.substring(8, 10);
                    $('#content').append(`
                        <div class="bookmark" id="bookmark">
                            <div class="mark-item">
                                <a href="/novel/episode/${epMap.epId}">
                                    <div class="text" id="text">${epMap.text}</div>
                                  <div class="title" id="title">${novelTitle} ${epMap.count}화 | ${formattedDate}</div>
                                </a>
                                <div class="deleteMark">
                                <div class="markdelete" id="markdelete" data-scid="${epMap.scid}" onclick="deleteBookmark(this)">x</div>

                                </div>
                            </div>
                        </div>
                    `);
                });

            } else {
                $('#content').append('<p>다른 책갈피가 없습니다.</p>');
            }
        },
        error: function (xhr, status, err) {
            alert('실패했습니다.');
        }
    });
}

function deleteBookmark(element) {
    // data-scid 속성에서 scid 값을 가져옵니다.
    const scid = element.getAttribute('data-scid');
    // scid 값을 사용하여 삭제 로직을 구현합니다.

    $.ajax({
        url: '/deleteBookMark',
        method: 'POST',
        data: {
            scid: scid,
        },
        success: function (response) {
            alert('삭제');
            if(response.success){
                bookmark();
            }else{
                alert('삭제 실패');
            }
        },
        error(err){
            console.log(err);
        }
    });

}

function puchased(ep_id){
    if (confirm("이 에피소드를 구매하시겠습니까? 100 코인이 차감됩니다.")) {
        $.ajax({
            url: '/pp/OkCoin',
            method: 'GET',
            success: function (response) {
                if(response.success){
                    $.ajax({
                        url: '/novel/insertPuchases',
                        method: 'POST',
                        data: {
                            epid: ep_id,
                        },
                        success: function (response) {
                            alert('성공');
                            location.href = '/novel/episode/'+ep_id;
                        },
                        error(err){
                            console.log(err);
                        }
                    });
                }else{
                    alert('코인이 부족합니다. 충전해 주세요');
                    location.href = '/pp/payment';
                }
            },
            error(err){
                console.log(err);
            }
        });
    }

}
