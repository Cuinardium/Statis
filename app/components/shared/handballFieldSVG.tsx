import React, {useMemo} from 'react';
import Svg, {Path, Line, Text as SVGText, G} from 'react-native-svg';
import {useColorScheme, View} from "react-native";
import {Colors} from "@/constants/Colors";
import {ShotResult, Zone} from "@/api/types";

type Point = {x: number, y: number};

interface ShotResultPathData {
    d: string;
    zone: ShotResult;
}

export type SVGZone = Zone | 'AREA_6M';

interface ZonePathData {
    d: string;
    zone: SVGZone;
}

const createGeometry = (scale_factor: number) => {
    const scale = scale_factor/15;
    const Sx = 3*scale;
    const Sy = 2.5*scale;

    const post_width = scale;
    const post_length = 3*Sx + 2*post_width;
    const post_height = 3*Sy + post_width;

    const backboard_width = 2*scale;
    const backboard_length = post_length + 2*backboard_width;
    const backboard_height = post_height + backboard_width;

    const post_start = {
        x: backboard_width,
        y: backboard_width,
    }

    const backboard_start = {
        x: 0,
        y: 0,
    }

    const radius6m = 1.2*Sx;
    const gap = 1.5*Sx;
    const radius9m = backboard_length/2 - gap/2;
    const radiusDiff = radius9m - radius6m

    const centerX = backboard_width + post_width + (3*Sx)/2
    const area_center = {
        xl: centerX - gap/2,
        xr: centerX + gap/2,
        y: backboard_width + post_width + 3*Sy,
    };

    const penalty_radius = radiusDiff/2.5;
    const penalty_text_size = scale*0.4;
    const stats_text_size = scale*0.5;
    const penalty_center = {
        xl: centerX - gap /15,
        xr: centerX + gap /15,
        y: area_center.y + radius6m
    }

    return {scale, post_start, post_length, post_height, post_width, backboard_start, backboard_length, backboard_height, backboard_width, Sx, Sy, area_center, radius6m, gap, radius9m, radiusDiff, penalty_center, penalty_radius, penalty_text_size, stats_text_size};
}

const rectPath = (p: Point, l: number, h: number): string =>
    `M${p.x},${p.y} h${l} v${h} h${-l} Z`;

const postPath = (p: Point, l: number, h: number, w: number): string =>
    `M${p.x},${p.y} h${l} v${h} h${-w} v${-h+w} h${-l+2*w} v${h-w} h${-w} Z`;

const generateBackboard = (g: ReturnType<typeof createGeometry>): ShotResultPathData => {
    return {
        d: postPath(g.backboard_start, g.backboard_length, g.backboard_height, g.backboard_width),
        zone: 'OUTSIDE'
    };
};

const generateGoalPost = (g: ReturnType<typeof createGeometry>): ShotResultPathData => {
    return {
        d: postPath(g.post_start, g.post_length, g.post_height, g.post_width),
        zone: 'CLANK'
    };
};

const generateGoalGrid = (g: ReturnType<typeof createGeometry>): ShotResultPathData[] => {
    const start = g.backboard_width + g.post_width;
    const goalZones : ShotResult[] = [
        'TOP_LEFT',
        'TOP_CENTER',
        'TOP_RIGHT',
        'CENTER_LEFT',
        'CENTER',
        'CENTER_RIGHT',
        'BOTTOM_LEFT',
        'BOTTOM_CENTER',
        'BOTTOM_RIGHT',
    ]
    return Array.from({ length: 9 }).map((_, i) => {
        const row = Math.floor(i / 3);
        const col = i % 3;
        const x = start + col * g.Sx;
        const y = start + row * g.Sy;
        return {
            d: rectPath({ x, y }, g.Sx, g.Sy),
            zone: goalZones[i]
        };
    });
};

const generate6m= (g: ReturnType<typeof createGeometry>):ZonePathData => {
    const centerXL = g.area_center.xl;
    const centerXR = g.area_center.xr;

    const x1 = centerXL - (g.radius6m), y1_4 = g.area_center.y;
    const x2 = centerXL, y2_3 = g.area_center.y + g.radius6m;
    const x3 = centerXR;
    const x4 = centerXR + g.radius6m;
    const d = `
            M ${x1} ${y1_4}
            A ${g.radius6m} ${g.radius6m} 0 0 0 ${x2} ${y2_3} 
            L ${x3} ${y2_3} 
            A ${g.radius6m} ${g.radius6m} 0 0 0 ${x4} ${y1_4}
            Z
        `;
    return {
        d,
        zone: 'AREA_6M'
    }
}

const generate6to9m = (g: ReturnType<typeof createGeometry>):ZonePathData[] => {
    const areaArcs:ZonePathData[] = [];
    const angle180 = Math.PI;
    const angle90= Math.PI/2;
    const angle40 = Math.PI/4.5;
    const angle150 = angle180 - angle40;
    const angles = [0, angle40, angle90, angle90, angle150, angle180];
    const anglesCos = angles.map((a) => Math.cos(a));
    const anglesSin = angles.map((a) => Math.sin(a));
    const interiorZones:Zone[] = [
        'INTERIOR_LEFT',
        'INTERIOR_CENTER_LEFT',
        'INTERIOR_CENTER',
        'INTERIOR_CENTER_RIGHT',
        'INTERIOR_RIGHT'
    ]
    for (let arcN = 0; arcN < 5; arcN++) {
        let d = ""
        if (arcN === 2) {
            const x1 = g.penalty_center.xl - (g.penalty_radius), y1_4 = g.penalty_center.y;
            const x2 = g.penalty_center.xl, y2_3 = g.penalty_center.y + g.penalty_radius;
            const x3 = g.penalty_center.xr;
            const x4 = g.penalty_center.xr + g.penalty_radius;
            d = `
                M ${x1} ${y1_4}
                A ${g.penalty_radius} ${g.penalty_radius} 0 0 0 ${x2} ${y2_3} 
                L ${x3} ${y2_3} 
                A ${g.penalty_radius} ${g.penalty_radius} 0 0 0 ${x4} ${y1_4}
                L ${g.area_center.xr} ${g.penalty_center.y}
                L ${g.area_center.xr} ${g.penalty_center.y + g.radiusDiff}
                L ${g.area_center.xl} ${g.penalty_center.y + g.radiusDiff}
                L ${g.area_center.xl} ${g.penalty_center.y}
                Z
            `;
        } else {
            if(arcN === 0 || arcN === 4) {

                const wallX = arcN === 0 ? 0:g.backboard_length;
                const arcType = arcN === 0 ? 1:0;
                const endX = arcN === 0 ? wallX + g.radiusDiff:wallX - g.radiusDiff;
                const centerX = arcN < 2 ? g.area_center.xl:g.area_center.xr;

                const cosE = arcN === 0 ? anglesCos[1]:anglesCos[4];
                const sinE = arcN === 0 ? anglesSin[1]:anglesSin[4];

                const x1_2 = wallX,
                    y2 = g.area_center.y + (g.radius9m * Math.tan(angle40));
                const x3 = centerX - (g.radius6m * cosE),
                    y3 = g.area_center.y + (g.radius6m * sinE);
                d = `
                    M ${x1_2} ${g.area_center.y}
                    L ${x1_2} ${y2}
                    L ${x3} ${y3}
                    A ${g.radius6m} ${g.radius6m} 0 0 ${arcType} ${endX} ${g.area_center.y}
                    Z
                `;
            } else {
                const cosS = anglesCos[arcN];
                const cosE = anglesCos[arcN+1];
                const sinS = anglesSin[arcN];
                const sinE = anglesSin[arcN+1];

                const centerX = arcN < 3 ? g.area_center.xl:g.area_center.xr;

                const x1 = centerX - (g.radius9m * cosS),
                    y1 = g.area_center.y + (g.radius9m * sinS);
                const x2 = centerX - (g.radius9m * cosE),
                    y2 = g.area_center.y + (g.radius9m * sinE);
                const x3 = x2 - ((g.radius6m-g.radius9m) * cosE),
                    y3 = g.area_center.y + (g.radius6m * sinE);
                const x4 = x1 - ((g.radius6m-g.radius9m) * cosS),
                    y4 = g.area_center.y + (g.radius6m * sinS);
                d = `
                    M ${x1} ${y1} 
                    A ${g.radius9m} ${g.radius9m} 0 0 0 ${x2} ${y2} 
                    L ${x3} ${y3} 
                    A ${g.radius6m} ${g.radius6m} 0 0 1 ${x4} ${y4}
                    Z
                `;
            }
        }

        areaArcs.push({
            d: d,
            zone: interiorZones[arcN]
        });
    }

    return areaArcs;
}

const generate9toMiddleData = (g: ReturnType<typeof createGeometry>):ZonePathData[] => {

    const areaArcs:ZonePathData[] = [];
    const angle180 = Math.PI;
    const angle90= Math.PI/2;
    const angle40 = Math.PI/4.5;
    const angle150 = angle180 - angle40;
    const angles = [angle40, angle90, angle150];
    const anglesCos = angles.map((a) => Math.cos(a));
    const anglesSin = angles.map((a) => Math.sin(a));

    const exteriorZones:Zone[] = [
        'EXTERIOR_CENTER_LEFT',
        'EXTERIOR_CENTER',
        'EXTERIOR_CENTER_RIGHT',
    ]

    for (let arcN = 0; arcN < 3; arcN++) {

        let d = ""
        if (arcN === 1) {
            d = d = rectPath({x: g.area_center.xl, y: g.area_center.y+g.radius9m}, g.gap, g.radius9m-g.radius6m);
        } else {
            const cosS = anglesCos[arcN];
            const sinS = anglesSin[arcN];

            const wallX = arcN < 2 ? 0:g.backboard_length;
            const arcType = arcN < 2? 1:0;
            const x3_4 = arcN < 2 ? g.area_center.xl:g.area_center.xr;


            const x1_2 = wallX,
                y1 = g.area_center.y + (g.radius9m * Math.tan(angle40));
            const y2_3 = g.area_center.y+g.radius9m + g.radiusDiff
            const y4 = g.area_center.y + g.radius9m
            const x5 = x3_4 - (g.radius9m * cosS),
                y5 = g.area_center.y + (g.radius9m * sinS);

            d = `
                    M ${x1_2} ${y1}
                    L ${x1_2} ${y2_3}
                    L ${x3_4} ${y2_3}
                    L ${x3_4} ${y4}
                    A ${g.radius9m} ${g.radius9m} 0 0 ${arcType} ${x5} ${y5}
                    Z
                `;
        }

        areaArcs.push({
            d: d,
            zone: exteriorZones[arcN]
        });
    }

    return areaArcs;
}

interface LineData {
    id: number;
    x1: number;
    y1: number;
    x2: number;
    y2: number;
}

const generateSectionDividers = (g: ReturnType<typeof createGeometry>):LineData[] => {

    const sectionDividers:LineData[] = [];
    const angle180 = Math.PI;
    const angle90= Math.PI/2;
    const angle40 = Math.PI/4.5;
    const angle150 = angle180 - angle40;
    const angles = [angle40, angle90, angle90, angle150];
    const anglesCos = angles.map((a) => Math.cos(a));
    const anglesSin = angles.map((a) => Math.sin(a));
    for (let dividerN = 0; dividerN < 4; dividerN++) {


        const cos = anglesCos[dividerN];
        const sin = anglesSin[dividerN];

        const wallX = dividerN < 2 ? 0:g.backboard_length;
        const centerX = dividerN < 2 ? g.area_center.xl:g.area_center.xr;


        const x1 = centerX - g.radius6m * cos,
            y1 = g.area_center.y + (g.radius6m * sin);
        const x2 = (0<dividerN && dividerN<3)? centerX:wallX,
            y2 = g.area_center.y + ((0<dividerN && dividerN<3)? g.radius9m+g.radiusDiff:g.radius9m *Math.tan(angle40));


        sectionDividers.push({
            id: dividerN,
            x1,
            y1,
            x2,
            y2,
        });
    }

    return sectionDividers;
}

const generateBehindHalfCourt = (g: ReturnType<typeof createGeometry>): ZonePathData => {
    return {
        d: rectPath({x:0, y:g.area_center.y + g.radius9m+g.radiusDiff}, g.backboard_length, g.radiusDiff),
        zone: 'BEHIND_HALF_COURT'
    };
};

const generatePenalty = (g: ReturnType<typeof createGeometry>): ZonePathData => {

    const x1 = g.penalty_center.xl - (g.penalty_radius), y1_4 = g.penalty_center.y;
    const x2 = g.penalty_center.xl, y2_3 = g.penalty_center.y + g.penalty_radius;
    const x3 = g.penalty_center.xr;
    const x4 = g.penalty_center.xr + g.penalty_radius;
    const d = `
            M ${x1} ${y1_4}
            A ${g.penalty_radius} ${g.penalty_radius} 0 0 0 ${x2} ${y2_3} 
            L ${x3} ${y2_3} 
            A ${g.penalty_radius} ${g.penalty_radius} 0 0 0 ${x4} ${y1_4}
            Z
        `;
    return {
        d,
        zone: 'PENALTY_POINT'
    }
};


interface HandballFieldSVGProps {
    scale?: number;
    selectedShotResultZone?: ShotResult | null;
    onSelectShotResultZone?: (zone: ShotResult) => void;
    selectedShotTakingZone?: SVGZone | null;
    onSelectShotTakingZone?: (zone: SVGZone) => void;
    zoneStats?: Record<SVGZone | ShotResult, string>;
    displayMode?: boolean;
}

const HandballFieldSVG = ({
        scale = 20,
        selectedShotResultZone,
        onSelectShotResultZone,
        selectedShotTakingZone,
        onSelectShotTakingZone,
        zoneStats,
        displayMode = true
    }:HandballFieldSVGProps) => {
    const g = useMemo(() => createGeometry((scale)), [scale]);
    const sectionDividers = generateSectionDividers(g);

    const handlePressShotResult = (zone: ShotResult)=> {
        if(displayMode) {
            return;
        }
        onSelectShotResultZone?.(zone);
    }
    const handlePressShotZone = (zone: SVGZone)=> {
        if(displayMode) {
            return;
        }
        onSelectShotTakingZone?.(zone);
    }

    const isSelectedShotResult = (zone: ShotResult) =>
        selectedShotResultZone === zone;

    const isSelectedShotZone = (zone: SVGZone) =>
        selectedShotTakingZone === zone;

    const goalGrid = useMemo(() => generateGoalGrid(g), [g]);
    const goalPost = useMemo(() => generateGoalPost(g), [g]);
    const backboard = useMemo(() => generateBackboard(g), [g]);
    const area6m = useMemo(() => generate6m(g), [g]);
    const area6to9mGrid = useMemo(() => generate6to9m(g), [g]);
    const area9toMiddleGrid = useMemo(() => generate9toMiddleData(g), [g]);
    const behindHalfCourt = useMemo(() => generateBehindHalfCourt(g), [g]);
    const penalty = useMemo(() => generatePenalty(g), [g]);
    const colorScheme = useColorScheme();
    const theme = Colors[colorScheme ?? 'dark'];

    return (
        <View style={{height: g.backboard_height + g.radius9m + g.radiusDiff*2}}>
            <Svg
                stroke={theme.onBackground}
            >
                {/* 9m dotted line */}
                <Path
                    fill={"transparent"}
                    strokeDasharray={6}
                    d={
                        `
                        M 0 ${g.backboard_height}
                        A ${g.radius9m} ${g.radius9m} 0 0 0 ${g.area_center.xl} ${g.area_center.y + g.radius9m}
                        L ${g.area_center.xr} ${g.area_center.y + g.radius9m}
                        A ${g.radius9m} ${g.radius9m} 0 0 0 ${g.backboard_length} ${g.backboard_height}
                        `
                    }
                />
                {/* Section Dividers */}
                {
                    sectionDividers.map((line:LineData) => (
                        <Line
                            key={`line-${line.id}`}
                            id={`line-${line.id}`}
                            x1={line.x1}
                            y1={line.y1}
                            x2={line.x2}
                            y2={line.y2}
                        />
                    ))
                }
                {/* Sidelines */}
                <Line
                    x1={0}
                    y1={g.area_center.y}
                    x2={0}
                    y2={g.area_center.y+g.radius9m+g.radiusDiff}
                />
                <Line
                    x1={g.backboard_length}
                    y1={g.area_center.y}
                    x2={g.backboard_length}
                    y2={g.area_center.y+g.radius9m+g.radiusDiff}
                />
                {/* Backboard as in 'outside' */}
                <G>
                    { zoneStats &&
                        <SVGText
                            x={g.backboard_length/2}
                            y={g.backboard_width/2}
                            fontSize={g.stats_text_size}
                            textAnchor={"middle"}
                            alignmentBaseline={"middle"}
                        >
                            {backboard.zone}
                        </SVGText>
                    }
                    <Path
                        d={backboard.d}
                        fill={isSelectedShotResult(backboard.zone)? theme.greenChipBackground:"transparent"}
                        onPressIn={() => handlePressShotResult(backboard.zone)}
                    />
                </G>

                {/* Goal post */}
                <G>
                    { zoneStats &&
                        <SVGText
                            x={g.backboard_length/2}
                            y={g.backboard_width + g.post_width/2}
                            fontSize={g.stats_text_size}
                            textAnchor={"middle"}
                            alignmentBaseline={"middle"}
                        >
                            {goalPost.zone}
                        </SVGText>
                    }
                    <Path
                        d={goalPost.d}
                        fill={isSelectedShotResult(goalPost.zone)? theme.greenChipBackground:"transparent"}
                        onPressIn={() => handlePressShotResult(goalPost.zone)}
                    />
                </G>

                {/* Goal grid */}
                {
                    zoneStats && goalGrid.map((square: ShotResultPathData, index) => (
                        <SVGText
                            key={square.zone + "stat"}
                            x={g.backboard_length/2 - g.Sx + (index%3) * g.Sx}
                            y={g.backboard_width+g.post_width+g.Sy/2 + Math.trunc(index/3) * g.Sy}
                            textAnchor={"middle"}
                            alignmentBaseline={"middle"}
                            fontSize={g.stats_text_size}
                        >
                            {square.zone}
                        </SVGText>
                    ))
                }
                {
                    goalGrid.map((square:ShotResultPathData) => (
                        <Path
                            key={square.zone}
                            d={square.d}
                            fill={isSelectedShotResult(square.zone)? theme.greenChipBackground:"transparent"}
                            onPressIn={() => handlePressShotResult(square.zone)}
                        />
                    ))
                }
                {/* 6m area */}
                <Path
                    d={area6m.d}
                    fill={isSelectedShotZone(area6m.zone)? theme.greenChipBackground:"transparent"}
                    onPressIn={() => handlePressShotZone(area6m.zone)}
                />

                {
                    zoneStats && area6to9mGrid.map((areaArc: ZonePathData, index) => (
                        <SVGText
                            key={areaArc.zone + "stat"}
                            x={
                                g.backboard_length/2 +
                                (index - 2) * g.Sx * (index === 0 || index === 4 ? 1 : 1.3)
                            }
                            y={g.backboard_height+g.radius9m  - g.radiusDiff/4 - Math.pow(index-2, 2) * g.Sy/3.5}
                            textAnchor={"middle"}
                            alignmentBaseline={"middle"}
                            fontSize={g.stats_text_size}
                        >
                            {areaArc.zone}
                        </SVGText>
                    ))
                }
                {/*6 to 9m grid areas */}
                {
                    area6to9mGrid.map((areaArc) => (
                        <Path
                            key={areaArc.zone}
                            d={areaArc.d}
                            stroke={"transparent"}
                            fill={isSelectedShotZone(areaArc.zone)? theme.greenChipBackground:"transparent"}
                            onPressIn={() => handlePressShotZone(areaArc.zone)}
                        />
                    ))
                }
                {/* 7m */}
                {
                    <G onPressIn={() => handlePressShotZone(penalty.zone)}>
                        <Path
                            d = {penalty.d}
                            fill = {isSelectedShotZone(penalty.zone) ? theme.greenChipBackground:"transparent"}
                        />
                        <SVGText
                            x={g.penalty_center.xl}
                            y={g.penalty_center.y + g.penalty_radius/1.4 }
                            fontSize={g.penalty_text_size}
                            fontWeight={200}
                        >
                            7m
                        </SVGText>
                        { zoneStats &&
                            <SVGText
                                x={g.backboard_length/2}
                                y={g.penalty_center.y - g.penalty_radius/2}
                                textAnchor={"middle"}
                                alignmentBaseline={"middle"}
                                fontSize={g.stats_text_size}
                            >
                                {penalty.zone}
                            </SVGText>
                        }
                    </G>
                }
                {/*9m to middle grid areas */}
                {
                    zoneStats && area9toMiddleGrid.map((exteriorAreaArc: ZonePathData, index) => (
                        <SVGText
                            key={exteriorAreaArc.zone + "stat"}
                            x={g.backboard_length/2 - g.Sx*1.5 + (index%3) * g.Sx*1.5}
                            y={g.backboard_height+g.radius9m  + g.radiusDiff/2 + Math.trunc(index/3) * g.Sy}
                            textAnchor={"middle"}
                            alignmentBaseline={"middle"}
                            fontSize={g.stats_text_size}
                        >
                            {exteriorAreaArc.zone}
                        </SVGText>
                    ))
                }
                {
                    area9toMiddleGrid.map((exteriorAreaArc) => (
                        <Path
                            key={exteriorAreaArc.zone}
                            d={exteriorAreaArc.d}
                            stroke={"transparent"}
                            fill={isSelectedShotZone(exteriorAreaArc.zone)? theme.greenChipBackground:"transparent"}
                            onPressIn={() => handlePressShotZone(exteriorAreaArc.zone)}
                        />
                    ))
                }
                {/* Behind middle field*/}
                {
                    <G>
                        { zoneStats &&
                            <SVGText
                                x={g.backboard_length/2}
                                y={g.backboard_height+g.radius9m + g.radiusDiff*1.5}
                                textAnchor={"middle"}
                                alignmentBaseline={"middle"}
                                fontSize={g.stats_text_size}
                            >
                                {behindHalfCourt.zone}
                            </SVGText>
                        }
                        <Path
                            d={behindHalfCourt.d}
                            fill={isSelectedShotZone(behindHalfCourt.zone)? theme.greenChipBackground:"transparent"}
                            onPressIn={() => handlePressShotZone(behindHalfCourt.zone)}
                        />
                        {/* to make the bottom line look as thick as the others */}
                        <Line
                            strokeWidth={2}
                            x1={0}
                            x2={g.backboard_length}
                            y1={g.backboard_height+g.radius9m + g.radiusDiff*2}
                            y2={g.backboard_height+g.radius9m + g.radiusDiff*2}
                        />
                    </G>
                }
            </Svg>
        </View>
    );
};

export  default HandballFieldSVG;
