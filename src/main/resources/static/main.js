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
                    redirect: "follow",
                });

                if (response.redirected) {
                    window.location.assign(response.url);
                    return;
                }

                if (response.ok) {
                    window.location.assign("/");
                    return;
                }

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

    const likeButton = document.querySelector(
        ".post__menu__personal .post__menu__btn"
    );
    const likeCountEl = document.querySelector(".like-count");

    if (likeButton) {
        likeButton.addEventListener("click", async (e) => {
            e.preventDefault();

            if (!postId) {
                alert("postId를 찾을 수 없습니다.");
                return;
            }

            try {
                const url = new URL("/post/like", window.location.origin);
                url.searchParams.set("postId", postId);

                const response = await fetch(url, {
                    method: "POST",
                    credentials: "include",
                    redirect: "follow",
                });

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

                const contentType = response.headers.get("content-type") || "";
                if (contentType.includes("application/json")) {
                    const result = await response.json();
                    if (likeCountEl && result.likeCount !== undefined) {
                        likeCountEl.textContent = String(result.likeCount);
                    }
                } else {
                    const text = await response.text();
                    if (likeCountEl) likeCountEl.textContent = text;
                }
            } catch (err) {
                console.error(err);
                alert("네트워크 오류");
            }
        });
    }

    // ---------------------------
    // Show all comments
    // ---------------------------
    const showAllBtn = document.getElementById("show-all-btn");

    if (showAllBtn) {
        showAllBtn.addEventListener("click", (e) => {
            e.preventDefault();

            // 숨겨진 댓글 전부 표시
            const hiddenComments = document.querySelectorAll(
                ".comment__item.hidden"
            );

            hiddenComments.forEach((comment) => {
                comment.classList.remove("hidden");
            });

            // 버튼 숨기기
            showAllBtn.style.display = "none";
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
