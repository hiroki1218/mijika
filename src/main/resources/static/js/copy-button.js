// 「コピー」ボタン：data-copy-target で指定した要素の文字をクリップボードにコピーする
// 「コピーしました」と表示するのは、最後に押したボタン1つだけ
const copyButtons = document.querySelectorAll("[data-copy-target]");
copyButtons.forEach((button) => {
    button.addEventListener("click", async () => {
        copyButtons.forEach((other) => {
            other.textContent = "コピー";
        });
        const target = document.getElementById(button.dataset.copyTarget);
        try {
            await navigator.clipboard.writeText(target.textContent.trim());
            button.textContent = "コピーしました";
        } catch (e) {
            button.textContent = "コピーできませんでした";
        }
    });
});
