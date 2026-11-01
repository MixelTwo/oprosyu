def summarize(question, answers):
    counts = dict.fromkeys(question["options"], 0)
    for answer in answers:
        for value in answer:
            counts[value] += 1
    return counts


if __name__ == "__main__":
    question = {"options": ["Да", "Нет"]}
    print(summarize(question, [["Да"], ["Нет"], ["Да"]]))
