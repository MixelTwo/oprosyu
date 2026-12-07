const app = document.querySelector('#app');

async function showList()
{
    app.innerHTML = '<div class="heading"><h1>Опросы</h1><a class="button" href="/new">Создать опрос</a></div><div id="surveys"></div>';
    const surveys = await request('/api/surveys');
    for (const survey of surveys)
    {
        const card = document.createElement('article');
        card.className = 'card';
        card.innerHTML = `<h2></h2><p class="muted"></p><div class="actions">
            <a class="button" href="/survey/${survey.id}">Заполнить</a>
            <a class="button secondary" href="/results/${survey.id}">Результаты</a>
            <button class="secondary">Удалить</button></div>`;
        card.querySelector('h2').textContent = survey.title;
        card.querySelector('p').textContent = `${survey.game} · ${survey.build} · Ответов: ${survey.count}`;
        card.querySelector('button').onclick = async () =>
        {
            if (!confirm('Удалить опрос и его ответы?')) return;
            await request(`/api/surveys/${survey.id}`, { method: 'DELETE' });
            showList();
        };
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

async function showSurvey(id)
{
    const survey = await request(`/api/surveys/${id}`);
    app.innerHTML = '<h1></h1><p class="muted"></p><p id="description"></p><form><div id="questions"></div><button>Отправить ответы</button></form>';
    app.querySelector('h1').textContent = survey.title;
    app.querySelector('.muted').textContent = `${survey.game} · ${survey.build}`;
    app.querySelector('#description').textContent = survey.description;
    const form = app.querySelector('form');
    for (const question of survey.questions)
    {
        const card = document.createElement('div');
        card.className = 'card';
        const title = document.createElement('h3');
        title.textContent = question.title;
        card.append(title);
        if (question.type === 'text')
        {
            const input = document.createElement('textarea');
            input.name = question.id;
            input.required = true;
            card.append(input);
        } else
        {
            const options = question.type === 'scale' ? ['1', '2', '3', '4', '5'] : question.options;
            for (const value of options)
            {
                const label = document.createElement('label');
                label.className = 'choice';
                const input = document.createElement('input');
                input.type = question.type === 'multiple' ? 'checkbox' : 'radio';
                input.name = question.id;
                input.value = value;
                input.required = input.type === 'radio';
                label.append(input, document.createTextNode(value));
                card.append(label);
            }
        }
        form.querySelector('#questions').append(card);
    }
    form.onsubmit = async event =>
    {
        event.preventDefault();
        const data = new FormData(form);
        const answers = Object.fromEntries(survey.questions.map(q => [q.id, data.getAll(q.id).map(v => v.trim()).filter(Boolean)]));
        if (Object.values(answers).some(values => !values.length))
        {
            alert('Ответьте на все вопросы');
            return;
        }
        await request(`/api/surveys/${id}/answers`, { method: 'POST', body: JSON.stringify(answers) });
        app.innerHTML = '<div class="card"><h1>Спасибо за участие!</h1><p>Ответы сохранены.</p><a href="/">На главную</a></div>';
    };
}

async function showResults(id)
{
    const survey = await request(`/api/surveys/${id}`);
    const results = await request(`/api/surveys/${id}/results`);
    app.innerHTML = '<h1></h1><p class="muted"></p><div class="actions"><a class="button" href="/survey/' + id + '">Открыть форму</a><button class="secondary">Копировать ссылку</button></div><div id="results"></div>';
    app.querySelector('h1').textContent = survey.title;
    app.querySelector('.muted').textContent = `${survey.game} · ${survey.build} · Ответов: ${results[0]?.count ?? 0}`;
    app.querySelector('button').onclick = async event =>
    {
        await navigator.clipboard.writeText(location.origin + '/survey/' + id);
        event.target.textContent = 'Ссылка скопирована';
    };
    for (const [i, result] of results.entries())
    {
        const card = document.createElement('article');
        card.className = 'card result';
        const heading = document.createElement('h3');
        heading.textContent = survey.questions[i].title;
        card.append(heading);
        if (result.mean !== null)
        {
            const mean = document.createElement('p');
            mean.textContent = `Средняя оценка: ${result.mean.toFixed(2)} из 5`;
            card.append(mean);
        }
        for (const row of result.rows)
        {
            const item = document.createElement('div');
            item.className = 'result__row';
            item.innerHTML = '<div class="heading"><span></span><span></span></div><div class="result__track"><div class="result__bar"></div></div>';
            item.querySelector('span').textContent = row.label;
            item.querySelector('span + span').textContent = `${row.count} · ${row.percent.toFixed(1)}%`;
            item.querySelector('.result__bar').style.width = `${row.percent}%`;
            card.append(item);
        }
        for (const text of result.texts)
        {
            const item = document.createElement('p');
            item.className = 'result__text';
            item.textContent = text;
            card.append(item);
        }
        if (!result.count) card.append('Ответов пока нет.');
        app.querySelector('#results').append(card);
    }
}

async function request(url, options = {})
{
    const response = await fetch(url, { headers: { 'Content-Type': 'application/json' }, ...options });
    if (!response.ok) throw new Error('Не удалось выполнить запрос');
    return response.json();
}

if (location.pathname === '/new') showEditor();
else if (location.pathname.startsWith('/survey/')) showSurvey(location.pathname.split('/')[2]);
else if (location.pathname.startsWith('/results/')) showResults(location.pathname.split('/')[2]);
else showList();
