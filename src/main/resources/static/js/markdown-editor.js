(() => {
  'use strict';
  const editor = document.getElementById('markdown-editor');
  if (!editor) return;
  const source = document.getElementById('content');
  const preview = document.getElementById('markdown-preview');
  const status = document.getElementById('markdown-status');
  const count = document.getElementById('markdown-count');
  const token = editor.closest('form').querySelector('input[name="_csrf"]');
  let timer, controller, revision = 0;
  // Prevent an older response from overwriting a newer preview.
  function schedule() {
    const seq = ++revision;
    clearTimeout(timer);
    if (controller) controller.abort();
    const text = source.value;
    count.textContent = `${text.length} / 100000 字符`;
    if (!text.trim()) {
      preview.textContent = '输入正文后显示预览。';
      status.textContent = '尚未输入正文';
      return;
    }
    status.textContent = '正在更新预览…';
    timer = setTimeout(async () => {
      const active = new AbortController();
      controller = active;
      try {
        const response = await fetch(editor.dataset.previewUrl, {
          method: 'POST', credentials: 'same-origin', redirect: 'error',
          headers: { 'Content-Type': 'application/x-www-form-urlencoded;charset=UTF-8', 'Accept': 'application/json' },
          body: new URLSearchParams({ content: text, _csrf: token.value }), signal: active.signal
        });
        if (!response.ok || !response.headers.get('Content-Type')?.includes('application/json')) {
          throw new Error('Preview request failed');
        }
        const data = await response.json();
        if (seq !== revision) return;
        if (typeof data.html !== 'string') throw new Error('Invalid preview');
        // This is sanitized server output, never raw source.value.
        preview.innerHTML = data.html;
        status.textContent = '预览已更新（未保存）';
      } catch (error) {
        if (error.name === 'AbortError' || seq !== revision) return;
        preview.textContent = '预览不可用，请确认登录状态及网络连接后重试。';
        status.textContent = '预览失败，正文仍保留';
      }
    }, 350);
  }
  const snippets = {
    heading: (s) => `\n## ${s || '小标题'}\n`,
    bold: (s) => `**${s || '粗体文字'}**`,
    italic: (s) => `*${s || '斜体文字'}*`,
    list: (s) => `\n- ${s || '列表内容'}\n`,
    quote: (s) => `\n> ${s || '引用内容'}\n`,
    code: (s) => '\n```java\n' + (s || 'System.out.println("Hello");') + '\n```\n',
    table: () => '\n| 技术 | 用途 |\n| --- | --- |\n| Java | 后端开发 |\n',
    link: (s) => `[${s || '链接文字'}](https://example.com)`
  };
  document.querySelectorAll('.md-toolbar button[data-md]').forEach(button => {
    button.addEventListener('click', () => {
      const insert = snippets[button.dataset.md];
      if (!insert) return;
      const start = source.selectionStart, end = source.selectionEnd;
      const value = insert(source.value.slice(start, end));
      if (source.value.length - (end-start) + value.length > 100000) {
        status.textContent = '正文已达到长度限制'; return;
      }
      source.setRangeText(value, start, end, 'end');
      source.focus(); schedule();
    });
  });
  preview.addEventListener('click', event => {
    if (event.target.closest('a')) event.preventDefault();
  });
  source.addEventListener('input', schedule);
  schedule();
})();
