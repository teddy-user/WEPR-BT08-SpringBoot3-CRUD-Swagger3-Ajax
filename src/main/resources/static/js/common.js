function escapeHtml(value) {
    if (value === null || value === undefined) return '';
    return String(value)
        .replace(/&/g, '&amp;')
        .replace(/</g, '&lt;')
        .replace(/>/g, '&gt;')
        .replace(/"/g, '&quot;')
        .replace(/'/g, '&#39;');
}

function formatVnd(amount) {
    const num = Number(amount);
    if (!Number.isFinite(num)) return '0 ₫';
    return num.toLocaleString('vi-VN') + ' ₫';
}

function showToast(message, type) {
    const container = document.getElementById('toastContainer');
    if (!container) return;
    const bgClass = type === 'danger' ? 'text-bg-danger'
        : type === 'warning' ? 'text-bg-warning'
            : 'text-bg-success';
    const el = document.createElement('div');
    el.className = 'toast align-items-center border-0 ' + bgClass;
    el.setAttribute('role', 'alert');
    el.setAttribute('aria-live', 'assertive');
    el.setAttribute('aria-atomic', 'true');
    el.innerHTML =
        '<div class="d-flex">' +
        '  <div class="toast-body">' + escapeHtml(message) + '</div>' +
        '  <button type="button" class="btn-close btn-close-white me-2 m-auto" data-bs-dismiss="toast" aria-label="Close"></button>' +
        '</div>';
    container.appendChild(el);
    const toast = new bootstrap.Toast(el, { delay: 3200 });
    el.addEventListener('hidden.bs.toast', () => el.remove());
    toast.show();
}

function extractAjaxError(xhr, fallback) {
    if (xhr && xhr.responseJSON && xhr.responseJSON.message) {
        return xhr.responseJSON.message;
    }
    if (xhr && xhr.responseText) {
        try {
            const parsed = JSON.parse(xhr.responseText);
            if (parsed.message) return parsed.message;
        } catch (_) {
            return xhr.responseText.slice(0, 180);
        }
    }
    return fallback || 'Đã xảy ra lỗi khi gọi API';
}

function bindImagePreview(inputSelector, previewSelector) {
    $(inputSelector).on('change', function () {
        const file = this.files && this.files[0];
        const preview = $(previewSelector);
        if (!file) {
            preview.addClass('d-none').attr('src', '');
            return;
        }
        const reader = new FileReader();
        reader.onload = function (ev) {
            preview.attr('src', ev.target.result).removeClass('d-none');
        };
        reader.readAsDataURL(file);
    });
}
