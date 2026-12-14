// Dependency-free test runner: every TEST registers itself, main() runs them all.
#include <cstdio>
#include <fstream>
#include <functional>
#include <iostream>
#include <memory>
#include <sstream>
#include <stdexcept>
#include <string>
#include <vector>

#include "canvas.hpp"
#include "figures.hpp"
#include "scene.hpp"

namespace {

struct TestCase {
    std::string name;
    std::function<void()> body;
};

std::vector<TestCase>& registry() {
    static std::vector<TestCase> tests;
    return tests;
}

struct Registrar {
    Registrar(const char* name, std::function<void()> body) { registry().push_back({name, std::move(body)}); }
};

struct AssertionFailed : std::runtime_error {
    using std::runtime_error::runtime_error;
};

#define TEST(name)                                         \
    static void name();                                    \
    static Registrar registrar_##name(#name, name);        \
    static void name()

#define CHECK(cond)                                                                                  \
    do {                                                                                             \
        if (!(cond)) {                                                                               \
            throw AssertionFailed(std::string(__FILE__) + ":" + std::to_string(__LINE__) + ": " #cond); \
        }                                                                                            \
    } while (0)

#define CHECK_EQ(actual, expected)                                                                    \
    do {                                                                                              \
        const auto a_ = (actual);                                                                     \
        const auto e_ = (expected);                                                                   \
        if (!(a_ == e_)) {                                                                            \
            std::ostringstream os_;                                                                   \
            os_ << __FILE__ << ":" << __LINE__ << ": " #actual " != " #expected "\n--- actual ---\n"  \
                << a_ << "\n--- expected ---\n" << e_ << "\n---";                                     \
            throw AssertionFailed(os_.str());                                                         \
        }                                                                                             \
    } while (0)

#define CHECK_THROWS(statement, ExceptionType)                                                        \
    do {                                                                                              \
        bool thrown_ = false;                                                                         \
        try {                                                                                         \
            statement;                                                                                \
        } catch (const ExceptionType&) {                                                              \
            thrown_ = true;                                                                           \
        }                                                                                             \
        CHECK(thrown_);                                                                               \
    } while (0)

std::string rendered(const oop::Canvas& canvas) {
    std::ostringstream out;
    canvas.render(out);
    return out.str();
}

/// Test double: a Canvas that only records calls, proving figures depend on the abstract interface alone.
class RecordingCanvas : public oop::Canvas {
public:
    RecordingCanvas(int w, int h) : Canvas(w, h) {}
    void plot(int x, int y, char symbol) override { plots.push_back({x, y, symbol}); }
    void render(std::ostream& out) const override { out << plots.size() << " plots"; }

    struct Plot {
        int x, y;
        char symbol;
    };
    std::vector<Plot> plots;
};

TEST(emptyCanvasIsFramed) {
    oop::AsciiCanvas canvas(4, 2);
    CHECK_EQ(rendered(canvas), std::string("|====|\n|    |\n|    |\n|====|\n"));
}

TEST(fillCharacterIsUsed) {
    oop::AsciiCanvas canvas(3, 1, '.');
    CHECK_EQ(rendered(canvas), std::string("|===|\n|...|\n|===|\n"));
}

TEST(plotIsClippedToTheCanvas) {
    oop::AsciiCanvas canvas(3, 2, '.');
    canvas.plot(-1, 0, 'X');
    canvas.plot(3, 0, 'X');
    canvas.plot(0, 2, 'X');
    canvas.plot(2, 1, 'Y');
    CHECK_EQ(rendered(canvas), std::string("|===|\n|...|\n|..Y|\n|===|\n"));
    CHECK_THROWS(canvas.at(3, 0), std::out_of_range);
}

TEST(invalidDimensionsAreRejected) {
    CHECK_THROWS(oop::AsciiCanvas(0, 5), std::invalid_argument);
    CHECK_THROWS(oop::AsciiCanvas(5, -1), std::invalid_argument);
}

TEST(rectangleAndSquare) {
    oop::AsciiCanvas canvas(6, 4, '.');
    oop::Rectangle(1, 1, 3, 2, '#').draw(canvas);
    oop::Square(5, 0, 1, '@').draw(canvas);
    CHECK_EQ(rendered(canvas),
             std::string("|======|\n"
                         "|.....@|\n"
                         "|.###..|\n"
                         "|.###..|\n"
                         "|......|\n"
                         "|======|\n"));
}

TEST(triangleGrowsDownwards) {
    oop::AsciiCanvas canvas(5, 4, ' ');
    oop::Triangle(1, 0, 4, '*').draw(canvas);
    CHECK_EQ(rendered(canvas),
             std::string("|=====|\n"
                         "| *   |\n"
                         "| **  |\n"
                         "| *** |\n"
                         "| ****|\n"
                         "|=====|\n"));
}

TEST(circleOfRadiusTwo) {
    oop::AsciiCanvas canvas(5, 5, '.');
    oop::Circle(2, 2, 2, 'o').draw(canvas);
    CHECK_EQ(rendered(canvas),
             std::string("|=====|\n"
                         "|..o..|\n"
                         "|.ooo.|\n"
                         "|ooooo|\n"
                         "|.ooo.|\n"
                         "|..o..|\n"
                         "|=====|\n"));
}

TEST(figuresAreClippedAtTheEdges) {
    oop::AsciiCanvas canvas(3, 3, '.');
    oop::Rectangle(-1, -1, 3, 3, '#').draw(canvas);
    oop::Square(2, 2, 5, '@').draw(canvas);
    CHECK_EQ(rendered(canvas), std::string("|===|\n|##.|\n|##.|\n|..@|\n|===|\n"));
}

TEST(negativeSizesAreRejected) {
    CHECK_THROWS(oop::Rectangle(0, 0, -1, 2, '#'), std::invalid_argument);
    CHECK_THROWS(oop::Triangle(0, 0, -1, '#'), std::invalid_argument);
    CHECK_THROWS(oop::Circle(0, 0, -1, '#'), std::invalid_argument);
}

TEST(figuresDrawThroughTheAbstractInterface) {
    RecordingCanvas canvas(10, 10);
    std::vector<std::unique_ptr<oop::Figure>> figures;
    figures.push_back(std::make_unique<oop::Square>(0, 0, 2, 'a'));
    figures.push_back(std::make_unique<oop::Triangle>(0, 0, 3, 'b'));
    for (const auto& figure : figures) {
        figure->draw(canvas);  // virtual dispatch: same call, different shape
    }
    CHECK_EQ(canvas.plots.size(), static_cast<std::size_t>(4 + 6));
    CHECK_EQ(figures[0]->name(), std::string("square"));
    CHECK_EQ(figures[1]->name(), std::string("triangle"));
}

TEST(laterFiguresOverpaintEarlierOnes) {
    oop::AsciiCanvas canvas(3, 1, '.');
    oop::Rectangle(0, 0, 3, 1, 'a').draw(canvas);
    oop::Rectangle(1, 0, 1, 1, 'b').draw(canvas);
    CHECK_EQ(canvas.at(0, 0), 'a');
    CHECK_EQ(canvas.at(1, 0), 'b');
    CHECK_EQ(canvas.at(2, 0), 'a');
}

TEST(sceneParsesAndRendersGolden) {
    std::istringstream in(
        "# demo\n"
        "canvas 8 4 .\n"
        "\n"
        "rectangle 0 0 3 2 #\n"
        "square 4 1 2 @\n"
        "triangle 0 2 2 *\n");
    const oop::Scene scene = oop::Scene::parse(in);
    CHECK_EQ(scene.figures().size(), static_cast<std::size_t>(3));
    CHECK_EQ(rendered(scene.toAscii()),
             std::string("|========|\n"
                         "|###.....|\n"
                         "|###.@@..|\n"
                         "|*...@@..|\n"
                         "|**......|\n"
                         "|========|\n"));
}

TEST(sceneAcceptsHashAsSymbolAndFillDefaultsToSpace) {
    std::istringstream in("canvas 3 1\nrectangle 0 0 1 1 #\n");
    const oop::Scene scene = oop::Scene::parse(in);
    CHECK_EQ(scene.fill(), ' ');
    CHECK_EQ(scene.toAscii().at(0, 0), '#');
}

TEST(sceneErrorsMentionTheLine) {
    const char* bad[] = {
        "square 1 1 2 #\n",                       // canvas missing
        "canvas 5 5\ncanvas 6 6\n",               // declared twice
        "canvas 0 5\n",                           // non-positive size
        "canvas 5 5\nsquare 1 1\n",               // missing arguments
        "canvas 5 5\nsquare 1 1 2 ##\n",          // symbol too long
        "canvas 5 5\nsquare 1 1 -2 #\n",          // negative size
        "canvas 5 5\nhexagon 1 1 2 #\n",          // unknown figure
        "canvas 5 5\nsquare 1 1 2 # junk\n",      // trailing text
        "",                                       // empty
    };
    for (const char* text : bad) {
        std::istringstream in(text);
        CHECK_THROWS(oop::Scene::parse(in), std::runtime_error);
    }
    std::istringstream in("canvas 5 5\n\nsquare x 1 2 #\n");
    try {
        oop::Scene::parse(in);
        CHECK(false);
    } catch (const std::runtime_error& e) {
        CHECK(std::string(e.what()).rfind("line 3:", 0) == 0);
    }
}

TEST(saveWritesTheRenderedPictureToAFile) {
    const std::string path = "canvas_test_output.txt";
    oop::AsciiCanvas canvas(3, 1, '.');
    oop::Square(0, 0, 1, 'x').draw(canvas);
    canvas.save(path);

    std::ifstream file(path, std::ios::binary);
    std::stringstream contents;
    contents << file.rdbuf();
    file.close();
    std::remove(path.c_str());
    CHECK_EQ(contents.str(), rendered(canvas));
    CHECK_THROWS(canvas.save("/nonexistent-dir/for/sure/out.txt"), std::runtime_error);
}

}  // namespace

int main() {
    int failed = 0;
    for (const TestCase& test : registry()) {
        try {
            test.body();
            std::cout << "[ ok ] " << test.name << '\n';
        } catch (const std::exception& e) {
            ++failed;
            std::cout << "[FAIL] " << test.name << "\n  " << e.what() << '\n';
        }
    }
    std::cout << (registry().size() - static_cast<std::size_t>(failed)) << "/" << registry().size() << " tests passed\n";
    return failed == 0 ? 0 : 1;
}
