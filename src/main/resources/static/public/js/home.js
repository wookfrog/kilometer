// 모든 메뉴를 가져옵니다.
const navItems = document.querySelectorAll('.nav-item');

// 현재 URL 경로 가져오기
const currentPath = window.location.pathname;

// URL에 따라 활성화 클래스 추가 (초기화)
navItems.forEach(item => {
    console.log("item URL 경로 >>>> " + item);
    if (item.getAttribute('href') === currentPath) {
        item.classList.add('active');
        item.classList.add('fw-bold');
    } else {
        item.classList.remove('active');
        item.classList.remove('fw-bold');
    }
});

console.log("현재 URL 경로 >>>> " + currentPath);

// 클릭 이벤트 추가 (사용자가 클릭 시 활성화 상태 변경)
navItems.forEach(item => {
    item.addEventListener('click', function () {
        // 모든 메뉴의 'active' 클래스 제거
        navItems.forEach(nav =>{
            nav.classList.remove('active');
            nav.classList.remove('fw-bold');
        } 
    );
    
    // 클릭한 메뉴에 'active' 클래스 추가
    this.classList.add('active');
    this.classList.add('fw-bold');
    });
});