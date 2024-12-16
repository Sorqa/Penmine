var g_search = ""; // 사용자가 검색한 키워드
let isBackMode = false;
function checkEnter(event) {
    if (event.key === 'Enter') {
        g_search = document.getElementById("topSearch").value; // 입력된 검색어를 가져옵니다.
        setAndStoreCookie(g_search); // 검색어를 쿠키에 저장
        search(); // 검색 실행
    }
}

function setAndStoreCookie(g_search) {
    console.log("셋쿠키");
    let checkingKeywordList = getCookie("keyword");
    let search_arr = checkingKeywordList ? JSON.parse(checkingKeywordList) : [];

    const today = new Date();
    const dateString = `${today.getMonth() + 1}.${today.getDate()}`; // MM.DD 형식으로 날짜 저장

    // 같은 검색어가 존재하지 않을 경우 추가
    if (!search_arr.some(item => item.keyword === g_search) && g_search.trim() !== "") {
        search_arr.unshift({ keyword: g_search, date: dateString }); // 검색어와 날짜를 배열의 처음에 추가

        // 10개 초과 시 가장 오래된 검색어 삭제
        if (search_arr.length > 10) {
            search_arr.pop(); // 가장 오래된 검색어 삭제
        }
        // 쿠키 설정
        setCookie("keyword", JSON.stringify(search_arr), 7); // 7일 동안 유효
    }
}


function setCookie(name, value, days) {
    const expires = new Date(Date.now() + days * 864e5).toUTCString();
    document.cookie = name + '=' + encodeURIComponent(value) + '; expires=' + expires + '; path=/';
}

function getCookie(name) {
    return document.cookie.split('; ').reduce((r, v) => {
        const parts = v.split('=');
        return parts[0] === name ? decodeURIComponent(parts[1]) : r;
    }, '');
}


function displayRecentKeywords(search_arr) {
    let recentKeywordTag = "";
    // 최근 검색어 목록 생성
    for (let i = 0; i < search_arr.length; i++) {
        recentKeywordTag += `
            <li>
                <a href='#' onclick='inputKeyword(this)'>${search_arr[i].keyword}</a>
                <span>${search_arr[i].date}</span>
                <a href='#' class='delete' onclick='deletekeyword(this)'>x</a>
            </li>`;
    }
    // id가 "keyword"인 요소에 HTML로 추가
    document.getElementById("keyword").innerHTML = recentKeywordTag;
}


function inputKeyword(element) {
    const keyword = element.textContent.split(' ')[0]; // 검색어만 가져오기
    console.log(keyword);
    document.getElementById("topSearch").value = keyword; // 검색 입력란에 검색어 입력
    search();
}
function deletekeyword(element){
    const listItem = element.closest('li'); // 삭제 버튼의 부모 <li> 찾기
    const keyword = listItem.querySelector('a').textContent.split(' ')[0]; // 키워드 가져오기
   // console.log(keyword);
    // 쿠키에서 검색어 목록을 가져옴
    let checkingKeywordList = getCookie("keyword");
    let search_arr = checkingKeywordList ? JSON.parse(checkingKeywordList) : [];

    // 검색어 목록에서 해당 검색어 제거
    search_arr = search_arr.filter(item => item.keyword !== keyword);

    // 업데이트된 검색어 목록을 쿠키에 다시 저장
    setCookie("keyword", JSON.stringify(search_arr), 7); // 유효 기간 7일, 업데이트
    displayRecentKeywords(search_arr); //변경된 내용 보여주기

}

function loadKeyword() {
    const recentDiv = document.getElementById('recent_keyword');
    // recent_keyword 요소를 표시
    recentDiv.style.display = 'block';
    // 쿠키에서 검색어 데이터를 가져옴
    let checkingKeywordList = getCookie("keyword");
    let search_arr = checkingKeywordList ? JSON.parse(checkingKeywordList) : [];

    // 검색어가 존재하면 목록을 표시
    if (search_arr.length > 0) {
        displayRecentKeywords(search_arr);
    } else {
        document.getElementById("keyword").innerHTML = "<p>키워드가 없습니다.</p>";
    }
}

// 클릭 이벤트를 문서에 추가하여 다른 곳을 클릭했을 때 recent div 숨기기
document.addEventListener('click', function(event) {
    const recentDiv = document.getElementById('recent_keyword');
    const searchInput = document.getElementById('topSearch');

    // 클릭한 요소가 recent div나 검색 입력 필드가 아닐 경우 숨김
    if (!recentDiv.contains(event.target) && event.target !== searchInput) {
        recentDiv.style.display = 'none';
    }
});

function search() {
    const searchTerm = document.getElementById('topSearch').value;
    $.ajax({
        url: '/novel/search',
        type: 'POST',
        data: { search: searchTerm },
        success: function(data) {
            if(data){
                //$('.sub-options').hide();
                updateSubtab(data.size, data.name, data.tag, data.total,data.desc);
                // $('.sub-container').hide();
                updateNovelList(data.list);
            }
        },
        error: function(error) {
            console.error("Error loading data: ", error);
        }
    });
}

function searchY(n) {
    const searchTerm = document.getElementById('topSearch').value;
    $.ajax({
        url: '/novel/searchY',
        type: 'POST',
        data: {
            search: searchTerm,
            n : n
        },
        success: function(data) {
            if(data){
                updateNovelList(data.list);
            }
        },
        error: function(error) {
            console.error("Error loading data: ", error);
        }
    });
}

function updateSubtab(size,name,tag,total,desc){
    // sub-options 내부의 기존 내용을 대체
    const subOptions = document.getElementById('sub-options');
    subOptions.innerHTML = `
            <div class="sub-tab">
                <div class="tab-menu">
                    <ul></ul>
                </div>
            </div>
        `;

    const tabMenu = subOptions.querySelector('.tab-menu ul');

    // 전체, 제목, 작가, 태그 탭 항목을 동적으로 생성
    const tabs = [
        { name: `전체 (${total})`, dataTab: 'all',functionType: 'search(1)'},
        { name: `제목 (${size})`, dataTab: 'title', isActive: true,functionType: 'search' },
        { name: `작가 (${name})`, dataTab: 'author',functionType: 'search(2)' },
        { name: `키워드 (${tag})`, dataTab: 'tag',functionType: 'search(3)'},
        { name: `작품소개 (${desc})`, dataTab: 'desc',functionType: 'search(4)'},
    ];

    tabs.forEach(tab => {
        const li = document.createElement('li');
        if (tab.isActive) {
            li.classList.add('active'); // 기본 활성화된 탭에 active 클래스 추가
        }

        const a = document.createElement('a');
        a.setAttribute('data-tab', tab.dataTab);
        a.href = '#'; // 링크 기본값 설정
        a.textContent = tab.name;

        // 클릭 이벤트 핸들러 추가
        a.addEventListener('click', function(event) {
            event.preventDefault(); // 기본 링크 클릭 이벤트 방지
            setActiveTab(tab.dataTab); // 선택된 탭 활성화 처리
            const functionToCall = isBackMode ? callFilterSearchFunction : callSearchFunction;
            functionToCall(tab.functionType); // 클릭된 탭에 맞는 함수 실행
        });

        li.appendChild(a);
        tabMenu.appendChild(li);
    });
}

function setActiveTab(dataTab) {
    const tabs = document.querySelectorAll('.tab-menu li');
    tabs.forEach(tab => {
        if (tab.querySelector('a').getAttribute('data-tab') === dataTab) {
            tab.classList.add('active'); // 선택된 탭에 active 클래스 추가
        } else {
            tab.classList.remove('active'); // 다른 탭은 active 클래스 제거
        }
    });
}

function callSearchFunction(functionType) {
    if (functionType === 'search') {
        search();
    } else {
        const searchNum = functionType.match(/\d+/)[0]; // 숫자만 추출 (1, 2, 3 등)
        searchY(searchNum); // searchY 함수에 숫자 전달
    }
}

function updateNovelList(list) {
    $('#no-content').empty();

    if (list.length === 0) {
        $('#no-content').append('<p>검색 결과가 없습니다.</p>');
        return;
    }
    list.forEach(nv => {
        $('#no-content').append(`
        <div class="novel-card">
           <div class="group">
            <div class="novel-title">
               <a href="/novel/detail/${nv.nv_id}">${nv.nv_title}&nbsp;&nbsp;|</a>
            </div>
            <div class="novel-author">${nv.nickname}</div>
          </div>  
            <div class="novel-desc">${nv.nv_desc}</div>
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
                
             <img src="/img/cover/${nv.cover_path}" alt="커버 이미지" class="novel-image">
        </div>
        <br>
        `);
    });
}

function tabkeyword(n){
    if(n === 1){
        loadKeyword();
    }else if(n === 2){
        popluskeyword();
    }
}

function popluskeyword() {
    const recentDiv = document.getElementById('recent_keyword');
    recentDiv.style.display = 'block';
    $.ajax({
        url: '/novel/poplus',
        type: 'GET',
        success: function (data) {
            // 데이터가 성공적으로 로드되면 recentKeywordTag 생성
            let recentKeywordTag = "";

            for (let i = 0; i < data.length; i++) {
                // 대문자 키를 소문자로 변환하여 접근
                const keyword = data[i].KEYWORD; // 대문자 키
                const searchCount = data[i].SEARCH_COUNT; // 대문자 키
                recentKeywordTag += `<li><a href='#' onclick='inputKeyword(this)'>${keyword} (${searchCount})</a></li>`;
            }

            document.getElementById("keyword").innerHTML = recentKeywordTag;
        },
        error: function (error) {
            console.error("Error loading data: ", error);
        }
    });
}

function sort() {
    g_search = document.getElementById("topSearch").value; // 입력된 검색어를 가져옵니다.
    const reset = document.getElementById("btn-reset");
    reset.style.display = 'block';

    const sortIcon = document.getElementById("sortIcon");
    sortIcon.className = "fa-solid fa-x";

    // onclick 속성 변경
    const sortButton = document.getElementById("sortButton");
    sortButton.setAttribute("onclick", "back()");

    //돋보기 검색 속성 변경
    const searchButton = document.getElementById("searchButton");
    searchButton.setAttribute("onclick","searchFileter(g_search)");

    // onclick 속성 변경
    const topSearch = document.getElementById("topSearch");
    topSearch.setAttribute("onkeypress", "filtercheckEnter(event)");
    //소설 안보이게
    const subcontainer = document.getElementById("sub-container");
    if (subcontainer) subcontainer.style.display = 'none';

    //필터 보이게
    const items = document.querySelectorAll(".item");
    items.forEach(item => {
        item.style.display = 'block';
    });

    const btnzone = document.getElementById("btn-zone");
    if (btnzone)btnzone.style.display='block';

// 전체작품과 다른 체크박스 간의 체크 제어 로직
    const allCheckbox = document.getElementById("favoriteGenre0"); // 전체작품 체크박스
    const genreCheckboxes = document.querySelectorAll("input[name='favoriteGenre']:not(#favoriteGenre0)"); // 나머지 체크박스

    allCheckbox.addEventListener("change", function() {
        if (allCheckbox.checked) {
            // 전체작품 체크 시 나머지 체크박스 해제
            genreCheckboxes.forEach(checkbox => checkbox.checked = false);
        }
    });

    genreCheckboxes.forEach(checkbox => {
        checkbox.addEventListener("change", function() {
            if (checkbox.checked) {
                // 다른 체크박스 체크 시 전체작품 해제
                allCheckbox.checked = false;
            } else {
                // 모든 체크박스 해제 시 전체작품 체크
                const isAnyChecked = Array.from(genreCheckboxes).some(cb => cb.checked);
                if (!isAnyChecked) {
                    allCheckbox.checked = true;
                }
            }
        });
    });

}

function back() {
    isBackMode = true;
    // 아이콘 원래대로 변경
    const sortIcon = document.getElementById("sortIcon");
    sortIcon.className = "fa-solid fa-arrow-down-wide-short";

    // onclick 속성 원래대로 변경
    const sortButton = document.getElementById("sortButton");
    sortButton.setAttribute("onclick", "sort()");
    const topSearch = document.getElementById("topSearch");
    topSearch.setAttribute("onkeypress", "filtercheckEnter(event)");

    const searchButton = document.getElementById("searchButton");
    searchButton.setAttribute("onclick","search()");

    //checkEnter(event)
    // 필터 요소 숨기기
    const items = document.querySelectorAll(".item");
    items.forEach(item => {
        item.style.display = 'none';
    });

    const btnzone = document.getElementById("btn-zone");
    if (btnzone)btnzone.style.display='none';

    const subContainer = document.getElementById("sub-container");
    if (subContainer) subContainer.style.display = 'block';

    const reset = document.getElementById("btn-reset");
    reset.style.display = 'none';

}

function filtercheckEnter(event) {
    if (event.key === 'Enter') {
        g_search = document.getElementById("topSearch").value; // 입력된 검색어를 가져옵니다.
        if(ExceptionFilter()){
            setAndStoreCookie(g_search); // 검색어를 쿠키에 저장
            searchFileter(g_search); // 검색 실행
        }else{
            alert('제외할 범위를 다시 지정해주세요');
        }

    }
}
function pageCheck(minChapter,maxChapter){
    switch (minChapter){
        case "total":
            return true;
        case "10":
            return true;
        case "30":
            if(maxChapter ==="10"){
                return false;
            }else {
                return true;
            }
        case "50":
            if(maxChapter ==="10"){
                return false;
            }else if(maxChapter ==="30"){
                return false;
            }else {
                return true;
            }
        case "100":
            return true;
        default:
            alert('잘못된 값입니다');
            return false;
    }
}
//keyword 있을 때 무조권 exIds 있게 확인 하는 function 필요
function searchFileter(g_search){
    const minChapter = document.getElementById("min-chapter").value;
    const maxChapter = document.getElementById("max-chapter").value;
    const interval = document.getElementById("interval").value; //등록일
    const orderby = document.getElementById("orderby").value;   //정렬기준
    const selectedRadio = document.querySelector('input[type=checkbox][name=end]:checked');
    const end = { checked: selectedRadio ? selectedRadio.value : null };
    const exceptionInput = document.getElementById("exception");
    const exception = exceptionInput && exceptionInput.value ? exceptionInput.value.split(',') : [];

    if (pageCheck(minChapter,maxChapter)) {
        const checkedBoxes = Array.from(document.querySelectorAll('input[name="favoriteGenre"]')).filter(checkbox => checkbox.checked);
        const genIds = checkedBoxes.map(checkbox => checkbox.getAttribute('data-genre'));
        //여기에  제외 검색어
        const checkedBoxes2 = Array.from(document.querySelectorAll('input[name="ex"]')).filter(checkbox => checkbox.checked);
        const exIds = checkedBoxes2.map(checkbox => checkbox.getAttribute('data-value'));

        var obj = {
            minChapter: minChapter,
            maxChapter: maxChapter,
            interval: interval,
            orderby: orderby,
            genIds: genIds,
            g_search:g_search,
            end : end,
            exception : exception,
            exIds : exIds
        };


        $.ajax({
            url: '/novel/searchFilter',
            method: 'POST',
            cache: false,
            contentType: 'application/json',
            data: JSON.stringify(obj),
            dataType: 'json',
            success: function(data) {
                back();
                if(data){
                    updateSubtab(data.size, data.name, data.tag, data.total,data.desc);
                    updateNovelList(data.list);
                }
            },
            error: function (error) {
                console.error("Error loading data: ", error);
            }
        });
    }else{
        alert('범위를 다시 지정해주세요');
    }
}

function searchFileterY(n){
    const searchTerm = document.getElementById('topSearch').value;
    const minChapter = document.getElementById("min-chapter").value;
    const maxChapter = document.getElementById("max-chapter").value;
    const interval = document.getElementById("interval").value; //등록일
    const orderby = document.getElementById("orderby").value;   //정렬기준
    const selectedRadio = document.querySelector('input[type=checkbox][name=end]:checked');
    const end = { checked: selectedRadio ? selectedRadio.value : null };
    const exceptionInput = document.getElementById("exception");
    const exception = exceptionInput && exceptionInput.value ? exceptionInput.value.split(',') : [];

    if (pageCheck(minChapter,maxChapter)) {
        const checkedBoxes = Array.from(document.querySelectorAll('input[name="favoriteGenre"]')).filter(checkbox => checkbox.checked);
        const genIds = checkedBoxes.map(checkbox => checkbox.getAttribute('data-genre'));
        //여기에  제외 검색어
        const checkedBoxes2 = Array.from(document.querySelectorAll('input[name="ex"]')).filter(checkbox => checkbox.checked);
        const exIds = checkedBoxes2.map(checkbox => checkbox.getAttribute('data-value'));

        var obj = {
            minChapter: minChapter,
            maxChapter: maxChapter,
            interval: interval,
            orderby: orderby,
            genIds: genIds,
            g_search:searchTerm,
            n:n,
            end : end,
            exception : exception,
            exIds : exIds
        };

        $.ajax({
            url: '/novel/searchFilterY',
            method: 'POST',
            cache: false,
            contentType: 'application/json',
            data: JSON.stringify(obj),
            dataType: 'json',
            success: function(data) {
                if(data){
                    updateNovelList(data.list);
                }
            },
            error: function (error) {
                console.error("Error loading data: ", error);
            }
        });
    }else{
        alert('범위를 다시 지정해주세요');
    }
}


function callFilterSearchFunction(functionType){
    const searchTerm = document.getElementById('topSearch').value;
    if(ExceptionFilter()){
        if (functionType === 'search') {
            searchFileter(searchTerm);
        } else {
            const searchNum = functionType.match(/\d+/)[0]; // 숫자만 추출 (1, 2, 3 등)
            searchFileterY(searchNum); // searchY 함수에 숫자 전달
        }
    } else {
        alert('제외할 목록을 설정해 주세요');
    }
}


function ExceptionFilter(){
    const exceptionInput = document.getElementById("exception");
    if (exceptionInput && exceptionInput.value.trim() === "") {
        return true; // 입력하지 않으면 true 반환
    }

    // 입력이 있으면 체크박스 체크 상태를 확인
    const checkedBoxes2 = Array.from(document.querySelectorAll('input[name="ex"]:checked'));  // checked된 체크박스만 필터링
    console.log(checkedBoxes2); // 배열의 상태를 확인

    // 체크된 체크박스가 있으면 true 반환, 없으면 false 반환
    return checkedBoxes2.length > 0;
}

function reset() {
    // 편수 선택 초기화
    document.getElementById("min-chapter").value = "total";
    document.getElementById("max-chapter").value = "total";

    // 등록일 선택 초기화
    document.getElementById("interval").value = "total";

    // 정렬기준 선택 초기화
    document.getElementById("orderby").value = "redate";

    // 장르 체크박스 초기화
    const genreCheckboxes = document.querySelectorAll('input[name="favoriteGenre"]');
    genreCheckboxes.forEach(checkbox => {
        checkbox.checked = (checkbox.id === "favoriteGenre0"); // 전체작품만 체크
    });

    // 완결 체크박스 초기화
    document.getElementById("end").checked = false;

    // 검색 제외 텍스트 초기화
    document.getElementById("exception").value = "";

    // 검색 제외 체크박스 초기화
    const exCheckboxes = document.querySelectorAll('input[name="ex"]');
    exCheckboxes.forEach(checkbox => {
        checkbox.checked = false;
    });
}

