document.addEventListener("DOMContentLoaded", () => {
    // Сохранение ответов в sessionStorage
    const inputs = document.querySelectorAll('input[name^="answer_"]');
    inputs.forEach(input => {
        const saved = sessionStorage.getItem(input.name);
        if (saved) input.value = saved;

        input.addEventListener("input", () => {
            sessionStorage.setItem(input.name, input.value);
        });
    });

    // Очистка хранилища при отправке формы
    const form = document.querySelector('.variant-form');
    if (form) {
        form.addEventListener('submit', () => {
            inputs.forEach(input => {
                sessionStorage.removeItem(input.name);
            });
        });
    }
});