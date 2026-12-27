package io.github.worldsmiths.prismatrix.puzzle;

import io.github.worldsmiths.core.d3.Camera;
import io.github.worldsmiths.core.d3.Environment;
import io.github.worldsmiths.core.d3.Model;
import io.github.worldsmiths.core.d3.ModelBatch;
import io.github.worldsmiths.core.d3.ModelBuilder;
import io.github.worldsmiths.core.d3.ModelInstance;
import io.github.worldsmiths.core.d3.OrthographicCamera;
import io.github.worldsmiths.core.d3.Ray;
import io.github.worldsmiths.core.EngineException;
import io.github.worldsmiths.core.d3.D3;
import io.github.worldsmiths.core.viewport.Viewport;
import io.github.worldsmiths.prismatrix.PrismatrixTheme;
import io.github.worldsmiths.prismatrix.optics.BeamPathTint;
import io.github.worldsmiths.prismatrix.optics.BoardState;
import io.github.worldsmiths.prismatrix.optics.Cell;
import io.github.worldsmiths.prismatrix.optics.OrbColorPalette;
import io.github.worldsmiths.prismatrix.optics.PieceType;
import io.github.worldsmiths.prismatrix.optics.Port;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * D3 pitched board: 38° X / 0° Y orthographic camera, pick-ray → {@link BoardPlane} (cell or
 * near-edge port), diagonal mirror blades, cell grid, persistent goal pads (entry white / exit
 * colored), recessed fixed décor with lock mark, and emissive beams that tint as the ray picks up
 * orb colors along the path.
 */
public final class BoardView {

    static final float PITCH_DEG = 38f;
    static final float YAW_DEG = 0f;
    static final float CAMERA_DISTANCE = 14f;

    private static final float DRAFT_H = 0.22f;
    private static final float FIXED_H = 0.14f;
    private static final float ORB_H = 0.36f;
    private static final float FIXED_ORB_H = 0.24f;
    private static final float ORB_SIZE = 0.55f;
    private static final float FIXED_ORB_SIZE = 0.42f;
    private static final float MIRROR_LEN = 0.92f;
    /** Thick enough that the beam does not read through the blade face. */
    private static final float MIRROR_THICK = 0.22f;
    private static final float LOCK_SIZE = 0.18f;
    private static final float LOCK_H = 0.08f;
    private static final float BEAM_Y = 0.14f;
    private static final float BEAM_THICK = 0.14f;
    /** Unit-length emissive box along local Z; scaled per segment. */
    private static final float BEAM_UNIT = 1f;
    private static final float GRID_H = 0.03f;
    private static final float GRID_THICK = 0.04f;
    private static final float PORT_PAD_H = 0.06f;
    private static final float PORT_PAD_W = 0.72f;
    private static final float PORT_PAD_D = 0.28f;
    /** Readable gold read on the current selected / practice pad. Matches Theme focus gold. */
    private static final float SELECTED_PORT_EMISSIVE_R = 1f;
    private static final float SELECTED_PORT_EMISSIVE_G = 0.78f;
    private static final float SELECTED_PORT_EMISSIVE_B = 0.22f;
    private static final float SELECTED_PORT_EMISSIVE_A = 1f;
    /** FORWARD {@code /}: blade along (1,0,-1) → eulerY +45°. BACK {@code \}: eulerY -45°. */
    private static final float FORWARD_YAW = 45f;
    private static final float BACK_YAW = -45f;

    private final D3 d3;
    private final int gridSize;
    private OrbColorPalette colorPalette = OrbColorPalette.defaultPalette();

    private OrthographicCamera camera;
    private Environment environment;
    private ModelBatch batch;
    private Model boardModel;
    private Model draftModel;
    private Model fixedMirrorModel;
    private Model fixedOrbModel;
    private Model lockModel;
    /** Indexed by tray channel 0..2 ({@link PieceType#ORB_1}/{@code ORB_2}/{@code ORB_3}). */
    private final Model[] orbModels = new Model[3];
    /** Indexed by Trace color mask 0..7 from {@link OrbColorPalette} mix LUT (0 = white). */
    private final Model[] beamModels = new Model[8];
    private final Model[] portColorModels = new Model[8];
    private Model gridLineXModel;
    private Model gridLineZModel;
    private Model portIdleModel;
    private ModelInstance boardInstance;
    private final List<ModelInstance> gridInstances = new ArrayList<ModelInstance>();
    private final List<ModelInstance> portInstances = new ArrayList<ModelInstance>();
    private final List<ModelInstance> draftInstances = new ArrayList<ModelInstance>();
    private final List<ModelInstance> beamInstances = new ArrayList<ModelInstance>();
    private int lastWidth = -1;
    private int lastHeight = -1;
    private int lastTopReserve = -1;
    private int lastBottomReserve = -1;
    private int topReservePx;
    private int bottomReservePx;
    private float lookShiftZ;
    private List<Cell> beamCells = Collections.emptyList();
    private Port beamEntryPort;
    private Port beamExitPort;
    /** Board used to accumulate orb color along beam cells (practice / owner IncomingFire). */
    private BoardState beamTintBoard;
    /** Firer result: entry pad white; exit pad in result color (no path cells). */
    private Port fireResultEntry;
    private Port fireResultExit;
    private int fireResultColor;

    public BoardView(D3 d3, int gridSize) {
        if (d3 == null) {
            throw new IllegalArgumentException("d3 must not be null");
        }
        if (gridSize < 1) {
            throw new IllegalArgumentException("gridSize must be >= 1");
        }
        this.d3 = d3;
        this.gridSize = gridSize;
    }

    /** Orb / beam / port colors. Recreates color meshes if resources already exist. */
    public void setColorPalette(OrbColorPalette palette) {
        OrbColorPalette next = palette == null ? OrbColorPalette.defaultPalette() : palette;
        if (next.id() == colorPalette.id() && batch != null) {
            return;
        }
        colorPalette = next;
        if (batch != null) {
            recreateColorModels();
        }
    }

    public OrbColorPalette colorPalette() {
        return colorPalette;
    }

    public void ensureSized(int screenWidth, int screenHeight) {
        ensureSized(screenWidth, screenHeight, 0, 0);
    }

    /**
     * Contain-fit the board into the band left after TOP/BOTTOM overlay reserves so B-side ports
     * sit above bottom chrome. Puzzle keeps the two-arg call with zero reserves.
     */
    public void ensureSized(int screenWidth, int screenHeight, int topReserve, int bottomReserve) {
        int w = screenWidth > 0 ? screenWidth : 800;
        int h = screenHeight > 0 ? screenHeight : 600;
        int top = Math.max(0, topReserve);
        int bottom = Math.max(0, bottomReserve);
        if (top + bottom >= h - 8) {
            top = 0;
            bottom = 0;
        }
        if (camera != null
                && w == lastWidth
                && h == lastHeight
                && top == lastTopReserve
                && bottom == lastBottomReserve) {
            return;
        }
        lastWidth = w;
        lastHeight = h;
        lastTopReserve = top;
        lastBottomReserve = bottom;
        topReservePx = top;
        bottomReservePx = bottom;
        int bandH = Math.max(8, h - top - bottom);
        float aspect = (float) w / (float) bandH;
        // Contain the square board + port strips in the remaining band. Portrait FIT (360×640) is
        // narrower than the board; sizing worldH first then worldW = worldH*aspect clips L/R ports.
        float span =
                BoardPlane.boardExtent(gridSize)
                        + 2f * BoardPlane.portStripMargin(gridSize)
                        + 4f;
        float worldW;
        float worldHBand;
        if (aspect >= 1f) {
            worldHBand = span;
            worldW = span * aspect;
        } else {
            worldW = span;
            worldHBand = span / aspect;
        }
        float worldH = worldHBand * ((float) h / (float) bandH);
        worldW = worldH * ((float) w / (float) h);
        float bandCenterY = top + bandH * 0.5f;
        float screenCenterY = h * 0.5f;
        lookShiftZ = ((bandCenterY - screenCenterY) / (float) h) * worldH;
        camera = d3.createOrthographicCamera(worldW, worldH);
        poseCamera();
        if (batch == null) {
            createSharedResources();
        }
    }

    /**
     * Input-space Y of a rim port after the last {@link #ensureSized}. Used to keep B-side ports
     * above the bottom dock. Pitch maps world Z through {@code cos(PITCH)}.
     */
    public float screenYOfPort(Port port) {
        requireCamera();
        float z = BoardPlane.portEdgeZ(port, gridSize);
        float cz = BoardPlane.boardCenterZ(gridSize) + lookShiftZ;
        double pitchRad = Math.toRadians(PITCH_DEG);
        float viewY = (float) ((z - cz) * Math.cos(pitchRad));
        float worldH = lastWorldH();
        float ndcY = worldH <= 0f ? 0f : (viewY / (worldH * 0.5f));
        return lastHeight * 0.5f - ndcY * lastHeight * 0.5f;
    }

    private float lastWorldH() {
        int bandH = Math.max(8, lastHeight - topReservePx - bottomReservePx);
        float aspect = (float) lastWidth / (float) bandH;
        float span =
                BoardPlane.boardExtent(gridSize)
                        + 2f * BoardPlane.portStripMargin(gridSize)
                        + 4f;
        float worldHBand = aspect >= 1f ? span : span / aspect;
        return worldHBand * ((float) lastHeight / (float) bandH);
    }

    /**
     * One pick-ray resolve against the pitched board plane: near-edge {@link Port} first, else
     * optics {@link Cell}. FakeD3 tests should {@code seedPickRay} a downward ray onto the
     * intended world hit (cell center or just outside a border within {@link
     * BoardPlane#portStripMargin}); screen coords are ignored by the fake seed.
     */
    /**
     * Gutter-gates the window pointer via {@link Viewport#windowToContent}, then resolves a pick
     * with the original window coords so {@link Camera#getPickRay} remaps once. Gutter taps return
     * an empty pick (no port/cell).
     */
    public Pick pickFromWindow(Viewport viewport, float windowX, float windowY) {
        if (viewport == null) {
            return Pick.miss();
        }
        float[] content = new float[2];
        if (!viewport.windowToContent(windowX, windowY, content)) {
            return Pick.miss();
        }
        return pick(windowX, windowY);
    }

    public Pick pick(float screenX, float screenY) {
        requireCamera();
        camera.update();
        Ray ray = camera.getPickRay(screenX, screenY);
        Port port = BoardPlane.portAt(ray, gridSize);
        if (port != null) {
            return Pick.port(port);
        }
        return Pick.cell(BoardPlane.cellAt(ray, gridSize));
    }

    public Cell pickCell(float screenX, float screenY) {
        return pick(screenX, screenY).cell();
    }

    /**
     * Hit-test expanded world-space port strips via pick-ray → board plane. Returns the port or
     * {@code null}.
     */
    public Port hitTestPortStrip(int inputX, int inputY) {
        return pick(inputX, inputY).port();
    }

    /** Clears the active Test Fire / practice / owner beam. */
    public void clearBeam() {
        beamCells = Collections.emptyList();
        beamEntryPort = null;
        beamExitPort = null;
    }

    /**
     * Sets the Trace path: rim → visited cell centers → exit rim. Segment color follows orb pickups
     * on the last bound board (white until the first orb).
     */
    public void setBeamPath(Port entryPort, List<Cell> cells, Port exitPort) {
        beamEntryPort = entryPort;
        beamExitPort = exitPort;
        if (cells == null) {
            beamCells = Collections.emptyList();
        } else {
            beamCells = Collections.unmodifiableList(new ArrayList<Cell>(cells));
        }
    }

    /**
     * Firer-facing result: light entry pad white and exit pad in {@code colorMask} (no path beam).
     * When exit is null (absorb), only the entry pad is lit white.
     */
    public void setFireResultPorts(Port entryPort, Port exitPort, int colorMask) {
        fireResultEntry = entryPort;
        fireResultExit = exitPort;
        fireResultColor = colorMask;
    }

    public void clearFireResultPorts() {
        fireResultEntry = null;
        fireResultExit = null;
        fireResultColor = 0;
    }

    /** Puzzle bind: goal pads, player + fixed pieces (recessed lock), sticky Test Fire beam. */
    public void render(PuzzleMode puzzle, Port activeTestFirePort) {
        requireCamera();
        syncPortPads(puzzle, activeTestFirePort);
        syncPuzzlePieces(puzzle);
        drawFrame();
    }

    /**
     * Mode-agnostic board bind for PvP phase-switch: pieces from {@link BoardState} (mirrors +
     * orbs), optional active port highlight, plus any beam set via {@link #setBeamPath}.
     */
    public void renderBoard(BoardState board, Port activePort) {
        requireCamera();
        syncPortPads(null, activePort);
        syncBoardPieces(board);
        drawFrame();
    }

    private void drawFrame() {
        poseCamera();
        camera.update();
        batch.begin(camera);
        batch.render(boardInstance, environment);
        for (ModelInstance inst : gridInstances) {
            batch.render(inst, environment);
        }
        for (ModelInstance inst : portInstances) {
            batch.render(inst, environment);
        }
        for (ModelInstance inst : draftInstances) {
            batch.render(inst, environment);
        }
        for (ModelInstance inst : beamInstances) {
            batch.render(inst, environment);
        }
        batch.end();
    }

    public void dispose() {
        if (batch != null) {
            batch.dispose();
            batch = null;
        }
        disposeModel(boardModel);
        disposeModel(draftModel);
        disposeModel(fixedMirrorModel);
        disposeModel(fixedOrbModel);
        disposeModel(lockModel);
        for (int i = 0; i < orbModels.length; i++) {
            disposeModel(orbModels[i]);
            orbModels[i] = null;
        }
        for (int i = 0; i < beamModels.length; i++) {
            disposeModel(beamModels[i]);
            beamModels[i] = null;
            disposeModel(portColorModels[i]);
            portColorModels[i] = null;
        }
        disposeModel(gridLineXModel);
        disposeModel(gridLineZModel);
        disposeModel(portIdleModel);
        boardModel = null;
        draftModel = null;
        fixedMirrorModel = null;
        fixedOrbModel = null;
        lockModel = null;
        gridLineXModel = null;
        gridLineZModel = null;
        portIdleModel = null;
        gridInstances.clear();
        portInstances.clear();
        draftInstances.clear();
        beamInstances.clear();
        camera = null;
    }

    private void recreateColorModels() {
        for (int i = 0; i < orbModels.length; i++) {
            disposeModel(orbModels[i]);
            orbModels[i] = null;
        }
        for (int i = 0; i < beamModels.length; i++) {
            disposeModel(beamModels[i]);
            beamModels[i] = null;
            disposeModel(portColorModels[i]);
            portColorModels[i] = null;
        }
        createOrbAndBeamModels(d3.createModelBuilder());
    }

    private void createOrbAndBeamModels(ModelBuilder builder) {
        for (int ch = 0; ch < 3; ch++) {
            float[] c = colorPalette.rgbaForPiece(PieceType.orb(ch));
            orbModels[ch] =
                    builder.createSphereEmissive(
                            ORB_SIZE,
                            ORB_SIZE,
                            ORB_SIZE,
                            12,
                            12,
                            c[0],
                            c[1],
                            c[2],
                            1f,
                            strongerEmissive(c[0]),
                            strongerEmissive(c[1]),
                            strongerEmissive(c[2]),
                            1f);
        }
        for (int mask = 0; mask < 8; mask++) {
            float[] c = colorPalette.rgba(mask);
            beamModels[mask] =
                    builder.createBoxEmissive(
                            BEAM_THICK,
                            BEAM_THICK,
                            BEAM_UNIT,
                            beamAlbedo(c[0]),
                            beamAlbedo(c[1]),
                            beamAlbedo(c[2]),
                            c[3],
                            strongerEmissive(c[0]),
                            strongerEmissive(c[1]),
                            strongerEmissive(c[2]),
                            c[3]);
            portColorModels[mask] =
                    builder.createBox(PORT_PAD_W, PORT_PAD_H, PORT_PAD_D, c[0], c[1], c[2], 1f);
        }
    }

    private void createSharedResources() {
        ModelBuilder builder = d3.createModelBuilder();
        float extent = BoardPlane.boardExtent(gridSize);
        boardModel = builder.createBox(extent, 0.05f, extent, 0.22f, 0.24f, 0.28f, 1f);
        draftModel =
                builder.createBox(
                        MIRROR_LEN, DRAFT_H, MIRROR_THICK, 0.88f, 0.88f, 0.92f, 1f);
        // Recessed / darker fixed mirrors.
        fixedMirrorModel =
                builder.createBox(
                        MIRROR_LEN, FIXED_H, MIRROR_THICK, 0.42f, 0.44f, 0.5f, 1f);
        fixedOrbModel =
                builder.createSphere(
                        FIXED_ORB_SIZE,
                        FIXED_ORB_SIZE,
                        FIXED_ORB_SIZE,
                        10,
                        10,
                        0.4f,
                        0.42f,
                        0.48f,
                        1f);
        lockModel = builder.createBox(LOCK_SIZE, LOCK_H, LOCK_SIZE, 0.92f, 0.78f, 0.28f, 1f);
        createOrbAndBeamModels(builder);
        gridLineXModel =
                builder.createBox(extent, GRID_H, GRID_THICK, 0.55f, 0.58f, 0.62f, 1f);
        gridLineZModel =
                builder.createBox(GRID_THICK, GRID_H, extent, 0.55f, 0.58f, 0.62f, 1f);
        portIdleModel =
                builder.createBox(PORT_PAD_W, PORT_PAD_H, PORT_PAD_D, 0.28f, 0.28f, 0.32f, 1f);
        boardInstance = d3.createInstance(boardModel);
        float cx = BoardPlane.boardCenterX(gridSize);
        float cz = BoardPlane.boardCenterZ(gridSize);
        boardInstance.setTranslation(cx, -0.025f, cz);
        bindAlbedoMap(boardInstance, PrismatrixTheme.ALBEDO_BOARD);
        buildGrid();
        environment = d3.createEnvironment();
        environment.setAmbientLight(0.5f, 0.5f, 0.52f, 1f);
        environment.addDirectionalLight(0.9f, 0.9f, 0.85f, -0.35f, -1f, -0.25f);
        batch = d3.createModelBatch();
    }

    private void buildGrid() {
        gridInstances.clear();
        float cx = BoardPlane.boardCenterX(gridSize);
        float cz = BoardPlane.boardCenterZ(gridSize);
        float gridY = GRID_H * 0.5f + 0.01f;
        for (int i = 0; i <= gridSize; i++) {
            float z = i * BoardPlane.CELL;
            ModelInstance alongX = d3.createInstance(gridLineXModel);
            alongX.setTranslation(cx, gridY, z);
            bindAlbedoMap(alongX, PrismatrixTheme.ALBEDO_BOARD);
            gridInstances.add(alongX);
            float x = i * BoardPlane.CELL;
            ModelInstance alongZ = d3.createInstance(gridLineZModel);
            alongZ.setTranslation(x, gridY, cz);
            bindAlbedoMap(alongZ, PrismatrixTheme.ALBEDO_BOARD);
            gridInstances.add(alongZ);
        }
    }

    private void syncPortPads(PuzzleMode puzzle, Port activeTestFirePort) {
        portInstances.clear();
        Set<Port> goalEntries = new HashSet<Port>();
        Map<Port, Integer> goalExitColors = new HashMap<Port, Integer>();
        if (puzzle != null) {
            for (GoalDefinition goal : puzzle.goals()) {
                goalEntries.add(goal.entryPort());
                goalExitColors.put(goal.exitPort(), Integer.valueOf(goal.colorMask()));
            }
        }
        float extent = BoardPlane.boardExtent(gridSize);
        float margin = BoardPlane.portStripMargin(gridSize);
        float portY = PORT_PAD_H * 0.5f + 0.02f;
        float outward = Math.min(margin * 0.55f, PORT_PAD_D * 0.55f);
        for (int i = 0; i < gridSize; i++) {
            placePortPad(
                    Port.of(Port.Side.T, i, gridSize),
                    BoardPlane.cellCenterX(i),
                    -outward,
                    0f,
                    portY,
                    goalEntries,
                    goalExitColors,
                    activeTestFirePort);
            placePortPad(
                    Port.of(Port.Side.B, i, gridSize),
                    BoardPlane.cellCenterX(i),
                    extent + outward,
                    0f,
                    portY,
                    goalEntries,
                    goalExitColors,
                    activeTestFirePort);
            placePortPad(
                    Port.of(Port.Side.L, i, gridSize),
                    -outward,
                    BoardPlane.cellCenterZ(i),
                    90f,
                    portY,
                    goalEntries,
                    goalExitColors,
                    activeTestFirePort);
            placePortPad(
                    Port.of(Port.Side.R, i, gridSize),
                    extent + outward,
                    BoardPlane.cellCenterZ(i),
                    90f,
                    portY,
                    goalEntries,
                    goalExitColors,
                    activeTestFirePort);
        }
    }

    private void placePortPad(
            Port port,
            float x,
            float z,
            float yawDeg,
            float portY,
            Set<Port> goalEntries,
            Map<Port, Integer> goalExitColors,
            Port activeTestFirePort) {
        Model model = portModelFor(port, goalEntries, goalExitColors);
        boolean selected =
                (activeTestFirePort != null && activeTestFirePort.equals(port))
                        || (beamExitPort != null && beamExitPort.equals(port) && beamEntryPort != null)
                        || (fireResultEntry != null && fireResultEntry.equals(port))
                        || (fireResultExit != null && fireResultExit.equals(port));
        float scaleY = selected ? 1.8f : 1f;
        float scaleXZ = selected ? 1.1f : 1f;
        ModelInstance inst = d3.createInstance(model);
        inst.setTranslationRotationScaling(
                x, portY * scaleY, z, 0f, yawDeg, 0f, scaleXZ, scaleY, scaleXZ);
        bindAlbedoMap(inst, PrismatrixTheme.ALBEDO_PORT);
        if (activeTestFirePort != null && activeTestFirePort.equals(port)) {
            inst.setEmissive(
                    SELECTED_PORT_EMISSIVE_R,
                    SELECTED_PORT_EMISSIVE_G,
                    SELECTED_PORT_EMISSIVE_B,
                    SELECTED_PORT_EMISSIVE_A);
        }
        portInstances.add(inst);
    }

    /**
     * Firer result overrides; else puzzle goal entry → white, goal exit → colorMask; else idle.
     * Entry wins when a port is both.
     */
    private Model portModelFor(
            Port port, Set<Port> goalEntries, Map<Port, Integer> goalExitColors) {
        if (fireResultEntry != null && fireResultEntry.equals(port)) {
            if (fireResultExit == null || !fireResultExit.equals(port)) {
                return portColorModels[0];
            }
        }
        if (fireResultExit != null && fireResultExit.equals(port)) {
            return portColorModels[fireResultColor & 7];
        }
        if (goalEntries.contains(port)) {
            return portColorModels[0];
        }
        Integer exitMask = goalExitColors.get(port);
        if (exitMask != null) {
            return portColorModels[exitMask.intValue() & 7];
        }
        return portIdleModel;
    }

    private void syncPuzzlePieces(PuzzleMode puzzle) {
        draftInstances.clear();
        beamInstances.clear();
        beamTintBoard = puzzle == null ? null : puzzle.mergedBoard();
        if (puzzle == null) {
            placeBeams();
            return;
        }
        for (int y = 0; y < gridSize; y++) {
            for (int x = 0; x < gridSize; x++) {
                PieceType piece = puzzle.pieceAt(x, y);
                if (piece == null) {
                    continue;
                }
                boolean fixed = puzzle.isFixed(x, y);
                if (piece == PieceType.FORWARD || piece == PieceType.BACK) {
                    Model model = fixed ? fixedMirrorModel : draftModel;
                    float h = fixed ? FIXED_H : DRAFT_H;
                    draftInstances.add(placeMirror(model, x, y, h * 0.5f, yawFor(piece)));
                    if (fixed) {
                        draftInstances.add(placeLock(x, y, h + 0.04f));
                    }
                } else if (piece.isOrb()) {
                    if (fixed) {
                        draftInstances.add(placeFixedOrb(x, y));
                        draftInstances.add(placeLock(x, y, FIXED_ORB_H + 0.06f));
                    } else {
                        draftInstances.add(placeOrb(piece, x, y));
                    }
                }
            }
        }
        placeBeams();
    }

    /** Bind pieces from a BoardState (mirrors as blades, orbs as spheres). No ghosts. */
    private void syncBoardPieces(BoardState board) {
        draftInstances.clear();
        beamInstances.clear();
        beamTintBoard = board;
        if (board != null) {
            for (int y = 0; y < gridSize; y++) {
                for (int x = 0; x < gridSize; x++) {
                    PieceType piece = board.pieceAt(x, y);
                    if (piece == null) {
                        continue;
                    }
                    if (piece == PieceType.FORWARD || piece == PieceType.BACK) {
                        draftInstances.add(
                                placeMirror(
                                        draftModel,
                                        x,
                                        y,
                                        DRAFT_H * 0.5f,
                                        yawFor(piece)));
                    } else if (piece.isOrb()) {
                        draftInstances.add(placeOrb(piece, x, y));
                    }
                }
            }
        }
        placeBeams();
    }

    private ModelInstance placeMirror(
            Model model, int opticsX, int opticsY, float y, float eulerY) {
        ModelInstance inst = d3.createInstance(model);
        inst.setTranslationRotationScaling(
                BoardPlane.cellCenterX(opticsX),
                y,
                BoardPlane.cellCenterZ(opticsY),
                0f,
                eulerY,
                0f,
                1f,
                1f,
                1f);
        bindAlbedoMap(inst, PrismatrixTheme.ALBEDO_MIRROR);
        return inst;
    }

    private ModelInstance placeOrb(PieceType type, int opticsX, int opticsY) {
        Model model = orbModelFor(type);
        ModelInstance inst = d3.createInstance(model);
        inst.setTranslationRotationScaling(
                BoardPlane.cellCenterX(opticsX),
                ORB_H * 0.5f + 0.04f,
                BoardPlane.cellCenterZ(opticsY),
                0f,
                0f,
                0f,
                1f,
                1f,
                1f);
        bindAlbedoMap(inst, PrismatrixTheme.ALBEDO_ORB);
        return inst;
    }

    private ModelInstance placeFixedOrb(int opticsX, int opticsY) {
        ModelInstance inst = d3.createInstance(fixedOrbModel);
        inst.setTranslationRotationScaling(
                BoardPlane.cellCenterX(opticsX),
                FIXED_ORB_H * 0.5f + 0.03f,
                BoardPlane.cellCenterZ(opticsY),
                0f,
                0f,
                0f,
                1f,
                1f,
                1f);
        bindAlbedoMap(inst, PrismatrixTheme.ALBEDO_ORB);
        return inst;
    }

    private ModelInstance placeLock(int opticsX, int opticsY, float y) {
        ModelInstance inst = d3.createInstance(lockModel);
        inst.setTranslationRotationScaling(
                BoardPlane.cellCenterX(opticsX),
                y,
                BoardPlane.cellCenterZ(opticsY),
                0f,
                0f,
                0f,
                1f,
                1f,
                1f);
        return inst;
    }

    private Model orbModelFor(PieceType type) {
        int ch = type.orbChannel();
        if (ch < 0) {
            return orbModels[0];
        }
        return orbModels[ch];
    }

    private static float yawFor(PieceType type) {
        return type == PieceType.FORWARD ? FORWARD_YAW : BACK_YAW;
    }

    /**
     * Segments along entry rim → cell centers → exit rim. Tint uses leave-based masks from {@link
     * BeamPathTint} (mix updates on the outbound leg after an orb).
     */
    private void placeBeams() {
        if (beamCells.isEmpty() && beamEntryPort == null) {
            return;
        }
        List<float[]> points = new ArrayList<float[]>();
        if (beamEntryPort != null) {
            points.add(
                    new float[] {
                        BoardPlane.portEdgeX(beamEntryPort, gridSize),
                        BoardPlane.portEdgeZ(beamEntryPort, gridSize)
                    });
        }
        for (Cell cell : beamCells) {
            points.add(
                    new float[] {
                        BoardPlane.cellCenterX(cell.x()), BoardPlane.cellCenterZ(cell.y())
                    });
        }
        if (beamExitPort != null) {
            points.add(
                    new float[] {
                        BoardPlane.portEdgeX(beamExitPort, gridSize),
                        BoardPlane.portEdgeZ(beamExitPort, gridSize)
                    });
        }
        if (points.size() == 1) {
            float[] p = points.get(0);
            ModelInstance inst = d3.createInstance(beamModels[0]);
            inst.setTranslationRotationScaling(p[0], BEAM_Y, p[1], 0f, 0f, 0f, 1f, 1f, 0.4f);
            beamInstances.add(inst);
            return;
        }
        List<Integer> masks =
                BeamPathTint.segmentMasks(
                        beamTintBoard, beamEntryPort, beamCells, beamExitPort);
        for (int i = 0; i < points.size() - 1; i++) {
            float[] a = points.get(i);
            float[] b = points.get(i + 1);
            int colorMask = i < masks.size() ? masks.get(i).intValue() : 0;
            addBeamSegment(a[0], a[1], b[0], b[1], colorMask);
        }
    }

    private void addBeamSegment(float ax, float az, float bx, float bz, int colorMask) {
        float dx = bx - ax;
        float dz = bz - az;
        float len = (float) Math.sqrt(dx * dx + dz * dz);
        if (len < 1e-4f) {
            return;
        }
        float yawDeg = (float) Math.toDegrees(Math.atan2(dx, dz));
        Model model = beamModels[colorMask & 7];
        ModelInstance inst = d3.createInstance(model);
        inst.setTranslationRotationScaling(
                (ax + bx) * 0.5f,
                BEAM_Y,
                (az + bz) * 0.5f,
                0f,
                yawDeg,
                0f,
                1f,
                1f,
                len / BEAM_UNIT);
        beamInstances.add(inst);
    }

    private void poseCamera() {
        float cx = BoardPlane.boardCenterX(gridSize);
        float cz = BoardPlane.boardCenterZ(gridSize) + lookShiftZ;
        double pitchRad = Math.toRadians(PITCH_DEG);
        float eyeY = (float) (CAMERA_DISTANCE * Math.cos(pitchRad));
        float eyeZ = (float) (cz + CAMERA_DISTANCE * Math.sin(pitchRad));
        camera.setPosition(cx + YAW_DEG, eyeY, eyeZ);
        camera.setUp(0f, 1f, 0f);
        camera.lookAt(cx, BoardPlane.PLANE_Y, cz);
        camera.setNear(0.1f);
        camera.setFar(100f);
    }

    private void requireCamera() {
        if (camera == null) {
            ensureSized(800, 600);
        }
    }

    private static float beamAlbedo(float channel) {
        return channel * 0.72f;
    }

    /** Stock emissive cannot exceed 1; lift each channel so beams and orbs read hotter. */
    private static float strongerEmissive(float channel) {
        return Math.min(1f, channel * 1.25f + 0.18f);
    }

    /**
     * Binds a packaged albedo map. Bare {@code FakeD3()} tests have no texture bag; production and
     * {@code FakeEngineServices} fail closed on a missing path.
     */
    private static void bindAlbedoMap(ModelInstance inst, String path) {
        try {
            inst.setAlbedoMap(path);
        } catch (EngineException e) {
            String message = e.getMessage();
            if (message != null && message.contains("textures not wired")) {
                return;
            }
            throw e;
        }
    }

    private static void disposeModel(Model model) {
        if (model != null) {
            model.dispose();
        }
    }

    /** Package-visible for resize assertions. */
    Camera camera() {
        return camera;
    }

    /** Result of a single pick-ray against the board plane. */
    public static final class Pick {
        private final Port port;
        private final Cell cell;

        private Pick(Port port, Cell cell) {
            this.port = port;
            this.cell = cell;
        }

        static Pick port(Port port) {
            return new Pick(port, null);
        }

        static Pick cell(Cell cell) {
            return new Pick(null, cell);
        }

        static Pick miss() {
            return new Pick(null, null);
        }

        public Port port() {
            return port;
        }

        public Cell cell() {
            return cell;
        }
    }
}
