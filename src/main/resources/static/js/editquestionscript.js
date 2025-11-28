const questionsContainer = document.querySelector('.questions-box');
const editModal = document.getElementById('edit-modal');
const editInput = document.getElementById('question-input');
const saveBtn = document.getElementById('save-btn');
const deleteBtn = document.getElementById('delete-btn');
const closeEditBtn = document.getElementById('close-btn');
const addButton = document.querySelector('.add-question');
const addModal = document.getElementById('add-modal');
const addInput = document.getElementById('new-question-input');
const addBtn = document.getElementById('add-btn');
const closeAddBtn = document.getElementById('close-add-btn');

let currentQuestion = null;
let currentQuestionId = null;

function attachQuestionListeners(button, id) {
    button.addEventListener('click', () => {
        currentQuestion = button;
        currentQuestionId = id;
        editInput.value = button.textContent;
        editModal.style.display = 'flex';
    });
}

document.querySelectorAll('.question').forEach(btn => {
    attachQuestionListeners(btn, btn.getAttribute('data-id'));
});

saveBtn.addEventListener('click', () => {
    if (!currentQuestionId) return;
    const newText = editInput.value.trim();
    if (!newText) return;

    fetch(`/questions/edit/${currentQuestionId}`, {
        method: 'POST',
        headers: {'Content-Type': 'application/x-www-form-urlencoded'},
        body: `text=${encodeURIComponent(newText)}`
    }).then(() => {
        currentQuestion.textContent = newText;
        editModal.style.display = 'none';
    });
});

deleteBtn.addEventListener('click', () => {
    if (!currentQuestionId) return;

    fetch(`/questions/delete/${currentQuestionId}`, {method: 'POST'})
        .then(() => {
            currentQuestion.remove();
            editModal.style.display = 'none';
        });
});

closeEditBtn.addEventListener('click', () => {
    editModal.style.display = 'none';
});

addButton.addEventListener('click', () => {
    addInput.value = '';
    addModal.style.display = 'flex';
});

addBtn.addEventListener('click', () => {
    const text = addInput.value.trim();
    if (!text) return;

    const categoryId = 1; // default category, change if needed

    fetch(`/questions/add`, {
        method: 'POST',
        headers: {'Content-Type': 'application/x-www-form-urlencoded'},
        body: `text=${encodeURIComponent(text)}&category_id=${categoryId}`
    })
        .then(response => response.json())
        .then(newQuestion => {
            const button = document.createElement('button');
            button.className = 'question';
            button.textContent = newQuestion.text;
            button.setAttribute('data-id', newQuestion.id);
            attachQuestionListeners(button, newQuestion.id);
            questionsContainer.appendChild(button);
            addModal.style.display = 'none';
        });
});

closeAddBtn.addEventListener('click', () => {
    addModal.style.display = 'none';
});
