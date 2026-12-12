(() => {
    const button = document.getElementById('refresh-captcha');
    const image = document.getElementById('captcha-image');
    const input = document.getElementById('captcha');
    if (!button || !image || !input) return;
    const url = new URL(image.src, window.location.href);
    button.addEventListener('click', () => {
        url.searchParams.set('t', String(Date.now()));
        input.value = '';
        image.src = url.toString();
        input.focus();
    });
})();
