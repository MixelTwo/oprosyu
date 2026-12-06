const app = document.querySelector('#app');

async function showList()
{
    app.innerHTML = '<div class="heading"><h1>Опросы</h1><a class="button" href="/new">Создать опрос</a></div><div id="surveys"></div>';
    const surveys = await request('/api/surveys');
    for (const survey of surveys)
    {
        const card = document.createElement('article');
        card.className = 'card';
        card.textContent = `${survey.title} — ${survey.game} ${survey.build}`;
        app.querySelector('#surveys').append(card);
    }
}

function showEditor()
{
    app.innerHTML = `<h1>Новый опрос</h1><form class="card">
        <label>Название<input name="title" required></label>
        <label>Игра<input name="game" required></label>
        <label>Сборка<input name="build" required></label>
        <label>Описание<textarea name="description"></textarea></label>
        </form><h2>Вопросы</h2><div id="questions"></div>
        <button id="add" type="button" class="secondary">+ Добавить вопрос</button>
        <button id="save">Создать опрос</button>`;
    const form = app.querySelector('form');
    const questions = app.querySelector('#questions');
    app.querySelector('#add').onclick = () => addQuestion(questions);
    app.querySelector('#save').onclick = () => form.requestSubmit();
    addQuestion(questions);
    app.querySelector('form').onsubmit = async event =>
    {
        event.preventDefault();
        const survey = Object.fromEntries(new FormData(event.target));
        survey.questions = [...questions.children].map(card => ({
            title: card.querySelector('input').value.trim(),
            type: card.querySelector('select').value,
            options: card.querySelector('textarea').value.split('\n').map(s => s.trim()).filter(Boolean)
        }));
        if (!survey.questions.length || survey.questions.some(q => !q.title ||
            (['single', 'multiple'].includes(q.type) && q.options.length < 2)))
        {
            alert('Заполните вопросы и добавьте не менее двух вариантов для вопросов с выбором.');
            return;
        }
        await request('/api/surveys', { method: 'POST', body: JSON.stringify(survey) });
        location.href = '/';
    };
}

function addQuestion(parent)
{
    const card = document.createElement('div');
    card.className = 'card question';
    card.innerHTML = `<div class="heading"><strong>Вопрос</strong><button type="button" class="secondary">Удалить</button></div>
        <label>Текст вопроса<input></label>
        <label>Тип<select><option value="single">Один вариант</option><option value="multiple">Несколько вариантов</option>
        <option value="scale">Шкала 1–5</option><option value="text">Свободный ответ</option></select></label>
        <label>Варианты (по одному на строку)<textarea></textarea></label>`;
    const select = card.querySelector('select');
    const options = card.querySelector('textarea');
    select.onchange = () =>
    {
        options.parentElement.hidden = !['single', 'multiple'].includes(select.value);
        if (options.parentElement.hidden) options.value = '';
    };
    card.querySelector('button').onclick = () => card.remove();
    parent.append(card);
}

async function request(url, options = {})
{
    const response = await fetch(url, { headers: { 'Content-Type': 'application/json' }, ...options });
    if (!response.ok) throw new Error('Не удалось выполнить запрос');
    return response.json();
}

if (location.pathname === '/new') showEditor();
else showList();
