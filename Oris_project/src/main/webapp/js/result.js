function toggleSolution(index) {
    const solution = document.getElementById('solution-' + index);
    const button = solution.previousElementSibling;

    if (solution.classList.contains('show')) {
        solution.classList.remove('show');
        button.innerHTML = '📝 Показать решение';
    } else {
        solution.classList.add('show');
        button.innerHTML = '📝 Скрыть решение';
    }
}

document.addEventListener('DOMContentLoaded', function() {
    <c:forEach var="entry" items="${results}" varStatus="status">
        <c:set var="task" value="${entry.key}" />
        <c:set var="isCorrect" value="${entry.value}" />
        <c:if test="${!isCorrect && not empty task.solutionText}">
            toggleSolution(${status.index});
        </c:if>
    </c:forEach>
});

document.addEventListener("DOMContentLoaded", () => {
    const inputs = document.querySelectorAll('input[name^="answer_"]');
    inputs.forEach(input => {
        sessionStorage.removeItem(input.name);
    });
});