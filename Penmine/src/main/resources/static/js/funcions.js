
function alarm() {

}

function coinDetails() {
    $.ajax({
        url: "/pp/coinList",
        type: "GET",
        success: function(data) {
            console.log('coinlist:', data);
            return gotofunctionDetails(data, 'coin');
        },
        error: function(err) {
            alert("코인 내역을 불러오는데 실패했습니다.");
            console.log(err);
        }
    });
}

function puchaeDetails() {
    $.ajax({
        url: "/novel/puchasedList",
        type: "GET",
        success: function(data) {
            console.log('purchasedlist:', data);
            return gotofunctionDetails(data, 'puchae');
        },
        error: function(err) {
            alert("구매 내역을 불러오는데 실패했습니다.");
            console.log(err);
        }
    });
}

function commentList() {
    $.ajax({
        url: "/novel/myCommentList",
        type: "GET",
        success: function(data) {
            console.log('commentlist:', data);
            return gotofunctionDetails(data, 'comment');
        },
        error: function(err) {
            alert("내 댓글 목록을 불러오는데 실패했습니다.");
            console.log(err);
        }
    });
}

function gotofunctionDetails(data, type) {
    console.log('data:', data);

    // Send data along with type to the server
    fetch('/index/functionDetails', {
        method: 'POST',
        headers: {
            'Content-Type': 'application/json'
        },
        body: JSON.stringify({ data: data, type: type })
    })
        .then(response => {
            if (response.ok) {
                location.href = "/index/functionDetailsPage";
            } else {
                alert("데이터 전송에 실패했습니다.");
            }
        })
        .catch(error => {
            alert("네트워크 오류");
            console.error(error);
        });
}








