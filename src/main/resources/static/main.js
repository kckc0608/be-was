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