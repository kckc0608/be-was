document.addEventListener("DOMContentLoaded", () => {
    // ---------------------------
    // Logout
    // ---------------------------
    const logoutBtn = document.getElementById("logout-btn");

    if (logoutBtn) {
        logoutBtn.addEventListener("click", async (e) => {
            e.preventDefault();

            try {
                const response = await fetch("/user/logout", {
                    method: "POST",
                    credentials: "include",
                    redirect: "follow"
                });

                // fetch는 302를 "따라가기만" 하고 화면은 안 바꿔줌 -> 직접 이동
                if (response.redirected) {
                    window.location.assign(response.url);
                    return;
                }

                if (response.ok) {
                    window.location.assign("/");
                    return;
                }

                // 예: 401/403 등
                const msg = await safeReadText(response);
                alert(`로그아웃 실패: ${response.status}\n${msg}`);
            } catch (err) {
                console.error(err);
                alert("네트워크 오류");
            }
        });
    }

    // ---------------------------
    // Like
    // ---------------------------
    const params = new URLSearchParams(window.location.search);
    const postId = params.get("postId");

    const likeButton = document.querySelector(".post__menu__personal .post__menu__btn");
    const likeCountEl = document.querySelector(".like-count"); // 없을 수도 있음

    if (likeButton) {
        likeButton.addEventListener("click", async (e) => {
            e.preventDefault();

            if (!postId) {
                alert("postId를 찾을 수 없습니다.");
                return;
            }

            try {
                // URL을 안전하게 구성 (인코딩 자동 처리)
                const url = new URL("/post/like", window.location.origin);
                url.searchParams.set("postId", postId);

                const response = await fetch(url, {
                    method: "POST",
                    credentials: "include",
                    redirect: "follow"
                });

                // 좋아요도 서버가 302로 로그인 페이지 보내는 케이스 대비
                if (response.redirected) {
                    window.location.assign(response.url);
                    return;
                }

                if (response.status === 401 || response.status === 403) {
                    window.location.assign("/login");
                    return;
                }

                if (!response.ok) {
                    const msg = await safeReadText(response);
                    alert(`좋아요 실패: ${response.status}\n${msg}`);
                    return;
                }

                // JSON이면 JSON으로, 아니면 text로 처리
                const contentType = response.headers.get("content-type") || "";
                if (contentType.includes("application/json")) {
                    const result = await response.json();
                    // 예상: { liked: true, likeCount: 12 }
                    console.log(result);

                    if (likeCountEl && typeof result.likeCount !== "undefined") {
                        likeCountEl.textContent = String(result.likeCount);
                    }
                } else {
                    const text = await response.text();
                    console.log(text);

                    if (likeCountEl) likeCountEl.textContent = text;
                }
            } catch (err) {
                console.error(err);
                alert("네트워크 오류");
            }
        });
    }

    // ---------------------------
    // helpers
    // ---------------------------
    async function safeReadText(response) {
        try {
            return await response.text();
        } catch {
            return "";
        }
    }
});