var g_search = ""; // 사용자가 검색한 키워드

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

   // displayRecentKeywords(search_arr);  최근 검색어를 화면에 표시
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
        recentKeywordTag += `<li><a href='#' onclick='inputKeyword(this)'>${search_arr[i].keyword} ${search_arr[i].date}</a></li>`;
    }
    //$('#recent_keyword').html(recentKeywordTag); // HTML에 추가
}

function inputKeyword(element) {
    const keyword = element.textContent.split(' ')[0]; // 검색어만 가져오기
    document.getElementById("topSearch").value = keyword; // 검색 입력란에 검색어 입력
}
let isLoading = false;
function loadKeyword() {
    if (isLoading) return; // 이미 호출 중이면 종료
    isLoading = true; // 호출 시작

    let checkingKeywordList = getCookie("keyword");
    let search_arr = checkingKeywordList ? JSON.parse(checkingKeywordList) : [];

    const queryParams = new URLSearchParams();
    search_arr.forEach(keyword => queryParams.append("keywords", JSON.stringify(keyword)));
    const uniqueQuery = `${queryParams.toString()}&timestamp=${Date.now()}`;


    fetch(`/novel/keyword?${uniqueQuery}`, {
        method: 'GET',
        cache: "no-store",
    })
        .then(response => {
            if (!response.ok) {
                throw new Error('네트워크 오류 발생');
            }
            return response.text();
        })
        .then(html => {
            document.getElementById("recent_keyword").innerHTML = html; // 서버에서 받은 HTML을 삽입
        })
        .catch(error => console.error('Error loading keywords:', error))
        .finally(() => {
            isLoading = false; // 요청 완료 후 플래그 초기화
        });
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
            callSearchFunction(tab.functionType); // 클릭된 탭에 맞는 함수 실행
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
            <img src="/img/cover/${nv.cover_path}" alt="커버 이미지" class="novel-image">
            <div class="group">
                <div class="novel-header">
                    <div class="novel-title">
                        <a href="/novel/detail/${nv.nv_id}">${nv.nv_title}</a>
                    </div>
                    <p>|</p>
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
                        <i class="fa-regular fa-thumbs-up"></i>
                        <span class="count">${nv.totalRating}</span>
                    </div>
                </div>
            </div>
        </div>
        `);
    });
}