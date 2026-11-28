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
        <button>Создать</button></form>`;
    app.querySelector('form').onsubmit = async event =>
    {
        event.preventDefault();
        const survey = Object.fromEntries(new FormData(event.target));
        survey.questions = [];
        await request('/api/surveys', { method: 'POST', body: JSON.stringify(survey) });
        location.href = '/';
    };
}

async function request(url, options = {})
{
    const response = await fetch(url, { headers: { 'Content-Type': 'application/json' }, ...options });
    if (!response.ok) throw new Error('Не удалось выполнить запрос');
    return response.json();
}

if (location.pathname === '/new') showEditor();
else showList();
