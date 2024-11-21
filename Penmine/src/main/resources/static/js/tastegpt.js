function summit(){
    const main = document.querySelector('input[name="main"]:checked').value;
    const element = document.querySelector('input[name="element"]:checked').value;
    const mood = document.querySelector('input[name="mood"]:checked').value;
    const background = document.querySelector('input[name="background"]:checked').value;
    //const subject = document.querySelector('input[name="subject"]:checked').value;
    console.log('선호 장르:', main);
    console.log('중요한 요소:', element);
    console.log('선호 분위기:', mood);
    console.log('선호 배경:', background);
    // console.log('선호 소재:', subject);
    /* const questionText =
             "선호하는 소설 배경은 '" + main + "'이며, '" + element + "' 이야기를 좋아합니다. " +
             "이야기의 제목, 소개, 내용, 또는 태그에 '" + mood + "'이(가) 반영되었으면 합니다. " +
             "소설의 장르, 소개, 내용, 또는 전반적인 분위기에는 '" + background + "'이(가) 어울리기를 바랍니다.";*/
    const questionText = JSON.stringify({
        genre: main, // 사용자가 선택한 장르
        character_trait: element, // 주인공의 매력 포인트
        theme: mood, // 이야기의 중요한 요소
        tone: background // 선호하는 분위기나 서사 구조
    });


    // JSON 형식의 데이터 생성
    const data = JSON.stringify({
        question:questionText
    });


    $.ajax({
        url : '/taste/Recommend',
        method : 'POST',
        cache : false,
        data: data, // JSON 데이터를 전달
        contentType: 'application/json', // JSON 데이터임을 명시
        dataType: 'json',
        success : function(res) {
            console.log(res);
            alert('보내기 성공');

            const novelNumbers = res.answer.match(/\d+/g).map(Number);
            console.log(novelNumbers); // 출력: [1, 4, 45]
            const novelIds = threeIds(novelNumbers);
            alert('소설번호: ' +  novelIds);
            getNovels(novelIds);
        },
        error : function(xhr, status, err) {
            alert('err: ' + err);
        }
    })
}


//중복검사
function threeIds(novelNumbers){
    // 중복 제거 후 오름차순 정렬
    const novelIds = Array.from(new Set(novelNumbers)).sort((a, b) => a - b);
    return novelIds;
}

function getNovels(novelIds){
    $.ajax({
        url : '/novel/getNovels',
        method : 'POST',
        cache : false,
        data:JSON.stringify({ novelIds }),
        contentType: 'application/json',
        dataType: 'html',
        success : function(res) {
            $('#taste').html(res);
        },
        error : function(xhr, status, err) {
            alert('err: ' + err);
        }
    })
}