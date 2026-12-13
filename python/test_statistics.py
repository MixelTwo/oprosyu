import unittest
from statistics import summarize, survey_results


class StatisticsTest(unittest.TestCase):
    def test_single_choice(self):
        result = summarize({"type": "single", "options": ["A", "B", "C"]}, [["A"], ["B"], ["A"], ["A"]])
        self.assertEqual(result["count"], 4)
        self.assertEqual(
            result["rows"],
            [
                {"label": "A", "count": 3, "percent": 75.0},
                {"label": "B", "count": 1, "percent": 25.0},
                {"label": "C", "count": 0, "percent": 0.0},
            ],
        )

    def test_multiple_choice(self):
        result = summarize({"type": "multiple", "options": ["A", "B", "C"]}, [["A", "B"], ["A"]])
        self.assertEqual(result["count"], 2)
        self.assertEqual(
            result["rows"],
            [
                {"label": "A", "count": 2, "percent": 100.0},
                {"label": "B", "count": 1, "percent": 50.0},
                {"label": "C", "count": 0, "percent": 0.0},
            ],
        )

    def test_scale(self):
        result = summarize({"type": "scale"}, [["2"], ["3"], ["4"]])
        self.assertEqual(result["mean"], 3.0)
        self.assertEqual([row["count"] for row in result["rows"]], [0, 1, 1, 1, 0])

    def test_text(self):
        result = summarize({"type": "text"}, [["Удобно"], ["Сложно"]])
        self.assertEqual(result["texts"], ["Удобно", "Сложно"])
        self.assertEqual(result["count"], 2)

    def test_empty_answers(self):
        for kind in ("single", "multiple", "scale", "text"):
            with self.subTest(kind=kind):
                result = summarize({"type": kind, "options": ["A", "B"]}, [])
                self.assertEqual(result["count"], 0)
                self.assertIsNone(result["mean"])
                self.assertEqual(result["texts"], [])
                self.assertEqual(len(result["rows"]), {"scale": 5, "text": 0}.get(kind, 2))
                self.assertTrue(all(row["count"] == 0 and row["percent"] == 0 for row in result["rows"]))

    def test_survey_results(self):
        questions = [{"id": 1, "type": "text"}, {"id": 2, "type": "scale"}]
        submissions = [{"1": ["Первый"], "2": ["2"]}, {"1": ["Второй"], "2": ["4"]}]
        results = survey_results(questions, submissions)
        self.assertEqual(results[0]["texts"], ["Первый", "Второй"])
        self.assertEqual(results[1]["mean"], 3.0)


if __name__ == "__main__":
    unittest.main()
