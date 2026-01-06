document.addEventListener("DOMContentLoaded", () => {
    document.querySelectorAll(".task-row").forEach(row => {
        const minus = row.querySelector(".btn-minus");
        const plus = row.querySelector(".btn-plus");
        const input = row.querySelector(".count-input");
        const maxCount = parseInt(row.getAttribute("data-max-count"));

        minus.addEventListener("click", () => {
            if (input.value > 0) input.value--;
        });

        plus.addEventListener("click", () => {
            if (input.value < maxCount) {
                input.value++;
            } else {
                alert(`Максимальное количество заданий для этой темы: ${maxCount}`);
            }
        });

        // Проверка при ручном вводе
        input.addEventListener("change", () => {
            if (input.value > maxCount) {
                alert(`Максимальное количество заданий для этой темы: ${maxCount}`);
                input.value = maxCount;
            }
            if (input.value < 0) {
                input.value = 0;
            }
        });
    });

    // Проверка формы перед отправкой
    document.getElementById("trainerForm").addEventListener("submit", function(e) {
        const inputs = document.querySelectorAll('.count-input');
        let hasSelectedTasks = false;

        inputs.forEach(input => {
            if (parseInt(input.value) > 0) {
                hasSelectedTasks = true;
            }
        });

        if (!hasSelectedTasks) {
            e.preventDefault();
            alert('Пожалуйста, выберите хотя бы одно задание для создания варианта');
        }
    });
});

function incrementCount(taskId) {
    const input = document.getElementById('count_' + taskId);
    const max = parseInt(input.getAttribute('max'));
    if (parseInt(input.value) < max) {
        input.value = parseInt(input.value) + 1;
        updateTotalCount();
    }
}

function decrementCount(taskId) {
    const input = document.getElementById('count_' + taskId);
    if (parseInt(input.value) > 0) {
        input.value = parseInt(input.value) - 1;
        updateTotalCount();
    }
}

function updateTotalCount() {
    let total = 0;
    const inputs = document.querySelectorAll('input[name^="count_"]');
    inputs.forEach(input => {
        total += parseInt(input.value) || 0;
    });
    document.getElementById('totalCount').textContent = total;

    // Динамически меняем текст кнопки
    const createBtn = document.querySelector('.btn-create');
    if (total > 0) {
        createBtn.innerHTML = `🚀 Создать вариант (${total} заданий)`;
    } else {
        createBtn.innerHTML = '🚀 Создать вариант';
    }
}

document.addEventListener('DOMContentLoaded', function() {
    updateTotalCount();

    document.querySelectorAll('.btn-plus').forEach(btn => {
        btn.addEventListener('click', function() {
            const taskId = this.closest('.task-row').querySelector('input').id.replace('count_', '');
            incrementCount(taskId);
        });
    });

    document.querySelectorAll('.btn-minus').forEach(btn => {
        btn.addEventListener('click', function() {
            const taskId = this.closest('.task-row').querySelector('input').id.replace('count_', '');
            decrementCount(taskId);
        });
    });
});

document.getElementById('trainerForm').addEventListener('submit', function(e) {
    const total = parseInt(document.getElementById('totalCount').textContent);
    if (total === 0) {
        e.preventDefault();
        alert('Пожалуйста, выберите хотя бы одно задание для создания варианта');
        return false;
    }
    if (total > 50) {
        e.preventDefault();
        alert('Слишком много заданий выбрано. Максимально допустимое количество: 50');
        return false;
    }
});