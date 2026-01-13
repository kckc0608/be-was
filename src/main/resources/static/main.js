document.addEventListener("DOMContentLoaded", () => {
    const logoutBtn = document.getElementById("logout-btn");
    if (!logoutBtn) return;

    logoutBtn.addEventListener("click", async (e) => {
        e.preventDefault();

        try {
            const response = await fetch("/user/logout", {
                method: "POST",
                credentials: "include",
                redirect: "follow" // 기본값이긴 한데 명시
            });

            // 서버가 302를 줘서 최종적으로 다른 페이지로 이동된 경우
            if (response.redirected) {
                window.location.href = response.url;
                return;
            }

            // 200으로 끝나는 설계라면 여기서 처리
            if (response.ok) {
                // 필요하면 기본 이동 경로 지정
                window.location.href = "/";
                return;
            }

            alert(`로그아웃 실패: ${response.status}`);
        } catch (err) {
            console.error(err);
            alert("네트워크 오류");
        }
    });
});

// URL 에서 postId 읽기
// 예: /post/view?postId=123
const params = new URLSearchParams(window.location.search);
const postId = params.get("postId");

// 좋아요 버튼 찾기
const likeButton = document.querySelector(
    ".post__menu__personal .post__menu__btn"
);

if (likeButton) {
    likeButton.addEventListener("click", async (e) => {
        e.preventDefault();

        if (!postId) {
            alert("postId를 찾을 수 없습니다.");
            return;
        }

        try {
            const response = await fetch(`/post/like?postId=${postId}`, {
                method: "POST"
            });

            if (!response.ok) {
                const text = await response.text();
                alert("좋아요 실패: " + text);
                return;
            }

            // 서버가 JSON 반환한다고 가정
            const result = await response.text();

            // 예: { liked: true, likeCount: 12 }
            console.log(result);

            // 좋아요 수 표시가 있다면 여기서 갱신 가능
            document.querySelector(".like-count").textContent = result;
        } catch (err) {
            console.error(err);
            alert("네트워크 오류");
        }
    });
}