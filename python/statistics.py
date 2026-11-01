import json
import sys


def summarize(question, answers):
    kind = question["type"]
    result = {"count": len(answers), "rows": [], "mean": None, "texts": []}
    if kind == "text":
        result["texts"] = [answer[0] for answer in answers]
    elif kind == "scale":
        result["rows"] = distribution(["1", "2", "3", "4", "5"], answers)
        if answers:
            result["mean"] = sum(int(a[0]) for a in answers) / len(answers)
    else:
        result["rows"] = distribution(question["options"], answers)
    return result


def distribution(options, answers):
    counts = dict.fromkeys(options, 0)
    for answer in answers:
        for value in answer:
            counts[value] += 1
    return [{"label": label, "count": count, "percent": count * 100.0 / len(answers) if answers else 0.0} for label, count in counts.items()]


def survey_results(questions, submissions):
    return [summarize(q, [s[str(q["id"])] for s in submissions]) for q in questions]


if __name__ == "__main__":
    fname = sys.argv[1] if len(sys.argv) > 1 else "python/example.json"
    with open(fname, encoding="utf-8") as file:
        data = json.load(file)
    print(json.dumps(survey_results(data["questions"], data["submissions"]), ensure_ascii=False, indent=2))
