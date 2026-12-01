# Pattern 121 · Computational Geometry

## 1. Understand the concept — what problem does this pattern solve?
Problems about points, lines, polygons and rectangles. Almost everything reduces to the **cross product**, done in **exact integer arithmetic**:
```
cross(O, A, B) = (A − O) × (B − O) = (Ax−Ox)(By−Oy) − (Ay−Oy)(Bx−Ox)
  > 0 : B is LEFT of O→A (counter-clockwise turn)
  = 0 : collinear
  < 0 : B is RIGHT (clockwise)
|cross| / 2 = area of triangle OAB
shoelace: 2·area(polygon) = |Σ (x_i·y_{i+1} − x_{i+1}·y_i)|
```
The tool kit:
- **orientation**: collinearity, point vs line, which way a polygon turns;
- **segment intersection**: the orientations of each segment's endpoints relative to the other, plus collinear-overlap cases;
- **convex hull**: monotone chain, O(n log n), with careful handling of collinear points;
- **distances squared**: compare lengths without floating point (valid square, rectangle diagonals);
- **slopes as reduced fractions** (dy/g, dx/g with a normalised sign): exact keys for "same line".

## 2. Understand brute force
Use doubles (slope = dy/dx, atan2), which suffer from rounding and division by zero, or check every pair, triple or quadruple of points.

## 3. Understand optimisation — why the new approach is better
Integer cross products and squared distances are **exact**, with no epsilon bugs, and use `long` to avoid overflow. Sorting plus a stack builds a hull in O(n log n) instead of O(n³). Grouping by an exact key (reduced slope, or diagonal midpoint and length) turns O(n⁴) quadruple checks into O(n²) pair work.

## Template
```java
static long cross(long[] o, long[] a, long[] b) { return (a[0]-o[0])*(b[1]-o[1]) - (a[1]-o[1])*(b[0]-o[0]); }
// monotone chain hull (strict: pop while cross <= 0; keep collinear boundary: pop while cross < 0)
sort points by (x, y); build lower hull left→right, upper hull right→left
```

## Interview talk
> "I'll stay in integers. The cross product tells me orientation and area exactly, so collinearity is cross == 0 and the side of a line is its sign. For the hull I sort by x and run the monotone chain, popping while the turn is clockwise. Lengths are compared squared, so I never take a square root."

## Problems

| Tier | Problem | Brute → Optimized → Better |
|---|---|---|
| Easy | [E01 · LC 1232 Check If It Is a Straight Line](Easy/E01_StraightLine.java) | compare slopes with doubles → cross products |
| Easy | [E02 · LC 1037 Valid Boomerang](Easy/E02_ValidBoomerang.java) | slope division → cross ≠ 0 |
| Easy | [E03 · LC 812 Largest Triangle Area](Easy/E03_LargestTriangle.java) | Heron with doubles → all triples with cross / 2 |
| Medium | [M01 · LC 593 Valid Square](Medium/M01_ValidSquare.java) | try orderings → 6 squared distances |
| Medium | [M02 · LC 223 Rectangle Area](Medium/M02_RectangleArea.java) | grid cells → A + B − overlap |
| Medium | [M03 · CSES 2191 Polygon Area](Medium/M03_PolygonArea.java) | triangle fan from point 0 → shoelace |
| Medium | [M04 · CSES 2189 Point Location Test](Medium/M04_PointLocation.java) | slope comparisons → sign of the cross product |
| Hard | [H01 · LC 149 Max Points on a Line](Hard/H01_MaxPointsOnLine.java) *(revisited)* | every pair + check all points O(n³) → reduced-slope map per anchor |
| Hard | [H02 · LC 587 Erect the Fence](Hard/H02_ErectTheFence.java) | edges with all points on one side O(n³) → monotone chain keeping collinear |
| Hard | [H03 · LC 963 Minimum Area Rectangle II](Hard/H03_MinAreaRectangleII.java) | all quadruples O(n⁴) → group diagonals by (midpoint, length²) |
| Hard | [H04 · CSES 2190 Line Segment Intersection](Hard/H04_SegmentIntersection.java) | solve with fractions → orientation tests |
