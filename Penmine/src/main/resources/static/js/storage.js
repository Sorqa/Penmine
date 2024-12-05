// 현재 탭을 추적하는 변수
let currentTab = 'received'; // 기본 탭은 받은 쪽지
// 받은 메시지 불러오기
function getReceivedMsg() {
    currentTab = 'received'; // 현재 탭 업데이트
    $.ajax({
        url: '/message/receivedMsg',
        type: 'GET',
        success: function (response) {
            updateTableContent(response);
        },
        error: function (xhr, status, error) {
            console.error('Error loading messages:', error);
        }
    });
}

// 보낸 메시지 불러오기
function getSentMsg() {
    currentTab = 'sent'; // 현재 탭 업데이트
    $.ajax({
        url: '/message/sentMsg',
        method: 'GET',
        success: function (response) {
            updateTableContent(response);
        },
        error: function (xhr, status, error) {
            console.error('Error loading sent messages:', error);
        }
    });
}

// 삭제된 메시지 불러오기
function getDeletedMsg() {
    currentTab = 'deleted'; // 현재 탭 업데이트
    $.ajax({
        url: '/message/deletedMsg',
        method: 'GET',
        success: function (response) {
            updateTableContent(response);
        },
        error: function (xhr, status, error) {
            console.error('Error loading deleted messages:', error);
        }
    });
}

// 삭제 버튼 클릭 시 동작
function trashed() {
    if (currentTab === 'deleted') {
        realdelete(); // 삭제된 메시지 탭에서만 realdelete 함수 호출
    } else {
        const checkedBoxes = Array.from(document.querySelectorAll('.message-checkbox')).filter(checkbox => checkbox.checked);
        const msIds = checkedBoxes.map(checkbox => checkbox.value);

        if (msIds.length === 0) {
            alert("삭제할 메시지를 선택하세요.");
            return;}
        if (confirm('쪽지를 삭제하시겠습니까?')) {
            $.ajax({
                url: '/message/delete',
                method: 'POST',
                contentType: 'application/json',
                data: JSON.stringify(msIds),
                success: function(response) {
                    if(response.deleted) {
                        alert('쪽지가 삭제되었습니다.');
                        if (currentTab === 'received'){
                            getReceivedMsg(); // 받은 쪽지 목록 업데이트
                        } else{
                            getSentMsg();
                        }

                    } else {
                        alert('삭제 실패');
                    }
                },
                error: function(xhr, status, error) {
                    console.error('삭제 실패:', error);
                }
            });
        }
    }
}
function realdelete() {
    const checkedBoxes = Array.from(document.querySelectorAll('.message-checkbox')).filter(checkbox => checkbox.checked);
    const msIds = checkedBoxes.map(checkbox => checkbox.value);
    if (msIds.length === 0) {
        alert("삭제할 메시지를 선택하세요.");
        return;}

    if (confirm('삭제된 쪽지를 영구적으로 삭제하시겠습니까?')) {
        $.ajax({
            url: '/message/realDelete', // 실제 삭제를 위한 API 엔드포인트
            method: 'POST',
            contentType: 'application/json',
            data: JSON.stringify(msIds),
            success: function(response) {
                if (response.deleted) {
                    alert('쪽지가 영구 삭제되었습니다.');
                    getDeletedMsg(); // 휴지통 목록 업데이트
                } else {alert('삭제 실패');}
            },
            error: function(xhr, status, error) {
                console.error('삭제 실패:', error);
            }
        });
    }
}

function readMsg(){
    const checkedBoxes = Array.from(document.querySelectorAll('.message-checkbox')).filter(checkbox => checkbox.checked);
    const msIds = checkedBoxes.map(checkbox => checkbox.value);

    $.ajax({
        url: '/message/readAll',
        method: 'POST',
        contentType: 'application/json',
        data: JSON.stringify(msIds),
        success: function(response) {
            if(response.readed) {
                alert('쪽지가 읽음으로 처리되었습니다.');
                if(currentTab === 'received'){
                    getReceivedMsg(); // 받은 쪽지 목록 업데이트
                }else if(currentTab === 'deleted'){
                    getDeletedMsg();
                }
            } else {
                alert('읽기 실패');
            }
        },
        error: function(xhr, status, error) {
            console.error('삭제 실패:', error);
        }
    });
}

function addHeader() {
    // sidebar와 main-header를 동적으로 생성하여 삽입
    const sidebar = document.createElement('div');
    sidebar.className = 'sidebar';

    const header = document.createElement('header');
    header.className = 'main-header';

    // header 내부 내용 생성
    const headerContent = `
        <div class="header">
            <div class="genre-box">
                <div class="logo-box">
                    <a href="/index">
                        <button style="border: none; background-color: transparent;">
                            <img src="/img/logo/logo.png" alt="Logo">
                        </button>
                    </a>
                </div>
              
            </div>
        </div>
    `;

    // header의 innerHTML을 설정
    header.innerHTML = headerContent;

    // body에 sidebar와 header를 삽입
    document.body.insertBefore(sidebar, document.body.firstChild);  // sidebar를 body의 처음에 삽입
    document.body.insertBefore(header, sidebar.nextSibling);        // header를 sidebar 바로 뒤에 삽입
}

// 테이블 내용을 업데이트하는 공통 함수
function updateTableContent(messages) {
    const tbody = document.querySelector('#storage tbody');

    tbody.innerHTML = '';  //기존 내용 초기화

    messages.forEach(function(message) {
        const tr = document.createElement('tr');
        tr.className = 'zA';
        tr.setAttribute('data-url', `/message/${message.msId}`);
        tr.style.cursor = 'pointer';

        // 클릭 이벤트 추가
        tr.onclick = function() {
            location.href = this.getAttribute('data-url');
        };

        // 읽지 않은 메시지 배경색 설정
        if (message.readYn === 0 || message.sender == no) {
            tr.style.backgroundColor = '#ADD8E6';
        }

        // 체크박스 생성
        const checkboxTd = document.createElement('td');

        const checkboxContainer = document.createElement('div');
        checkboxContainer.className = 'checkbox-container'; // 기존 CSS 유지

        const checkboxInput = document.createElement('input');
        checkboxInput.type = 'checkbox';
        checkboxInput.className = 'message-checkbox';
        checkboxInput.id = message.msId;
        checkboxInput.value = message.msId;
        checkboxInput.onclick = function(event) {
            event.stopPropagation(); // 체크박스 클릭 시 tr로의 이벤트 전파 방지
            handleCheckboxClick(event); // 체크박스 처리 함수 호출
        };

        //checkboxContainer.appendChild(checkboxInput);
        checkboxTd.appendChild(checkboxInput);
        tr.appendChild(checkboxTd);

        // 메시지 정보 추가
        const infoTd = document.createElement('td');
        infoTd.innerHTML = `
    <div class="message-info">
        <span>${message.senderName}</span>
        <span>${message.msTitle}</span>
        <span>${message.createdDt}</span>
    </div>
    `;
        tr.appendChild(infoTd);

        tbody.appendChild(tr);
    });
}

// 체크박스 클릭 시 추가 작업 처리
function handleCheckboxClick(event) {
    event.stopPropagation();
    const checkboxes = document.querySelectorAll('.message-checkbox');
    const checked = Array.from(checkboxes).some(checkbox => checkbox.checked);
    document.querySelector('.etc').style.display = checked ? 'block' : 'none';
}