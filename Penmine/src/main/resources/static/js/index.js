

// 페이지 로드 후 채팅 데이터를 서버에서 가져오는 요청을 보냅니다.
function chatStart() {
    $.ajax({
        url: "/ws/in",
        type: "GET",
        success: function(data) {
            // Hide the entire chat-icons container and show chat content
            $("#chat-icons").hide(); // Hide the chat-icons container
            $("#chat-content").html(`
                <div id="chat-header">
                    <span id="chat-message">홈페이지 이용에 궁금한 점을 물어보세요</span>
                    <img src="/img/etc/x.png" alt="close" id="chat-close-icon" onclick="closeChat()">
                </div>
                <div id="chat-body">${data}</div>
            `).css("display", "block");
        },
        error: function(err) {
            alert("채팅 정보를 가져오는 데 실패했습니다.");
            console.log('채팅 오류 :'+err);
        }
    });
}

function closeChat(){
    $("#chat-content").hide();
    $("#chat-icons").css("display","block");
}

function chatClose(){
    $("#chat-icons").hide();
}

// 클릭 이벤트를 문서에 추가하여 다른 곳을 클릭했을 때 recent div 숨기기
document.addEventListener('click', function(event) {
    const functiontDiv = document.getElementById('functions');

    // 클릭한 요소가 recent div나 검색 입력 필드가 아닐 경우 숨김
    if (!functiontDiv.contains(event.target)) {
        functiontDiv.style.display = 'none';
    }
});

function functions(){
    const nickname = document.getElementById('nickname').textContent;
    $.ajax({
        url: "/pp/getCoin",
        type: "GET",
        success: function(data) {
            $.ajax({
                url: "/index/getfunctions",
                type: "GET",
                data: {
                    nickname : nickname,
                    coin : data,
                },
                success: function(response) {
                    document.getElementById('functions').style.display='block';
                    $("#functions").html('');
                    $("#functions").html(response);
                },
                error: function(err) {
                    console.log('에러입니다.'+err);
                }
            });
        },
        error: function() {
            alert("코인을 불러오는데 실패했습니다.");
        }
    });
}

