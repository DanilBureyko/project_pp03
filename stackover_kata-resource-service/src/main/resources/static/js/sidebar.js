/**
 * Загрузка сайдбара
 * Файл для динамической загрузки сайдбара
 */
console.log('Sidebar.js загружен');

// Имитация загрузки
setTimeout(function() {
    const placeholder = document.getElementById('sidebar-placeholder');
    if (placeholder) {
        placeholder.innerHTML = `
            <i class="fas fa-check-circle fa-2x d-block" style="color: #28a745;"></i>
            <p class="mb-0"><strong>Сайдбар загружен</strong></p>
            <small class="text-muted">Данные получены из /js/sidebar.js</small>
            <div class="mt-2 small text-success">
                <i class="fas fa-check me-1"></i> загружено динамически
            </div>
        `;
        placeholder.style.borderColor = '#28a745';
    }
}, 1000);