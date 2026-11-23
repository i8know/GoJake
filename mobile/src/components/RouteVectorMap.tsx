import React from 'react';
import { StyleSheet, Text, View } from 'react-native';
import Svg, { Circle, Line, Path } from 'react-native-svg';
import { Colors } from '../theme/tokens';

interface RouteVectorMapProps {
  mode: 'gosafe' | 'guardian' | 'carpool';
  alertActive?: boolean;
  driverLabel?: string;
  secondaryLabel?: string;
  height?: number;
}

export function RouteVectorMap({
  mode,
  alertActive = false,
  driverLabel = 'Pak Bambang • 38 km/h',
  secondaryLabel = 'SCBD Tower 2',
  height = 220,
}: RouteVectorMapProps) {
  return (
    <View style={[styles.container, { height }]}>
      <Svg width="100%" height="100%" viewBox="0 0 360 220">
        {/* Light urban street grid */}
        {[36, 72, 108, 144, 180, 216, 252, 288, 324].map((x) => (
          <Line key={`vx-${x}`} x1={x} y1={0} x2={x} y2={220} stroke="#CBD5E1" strokeWidth={0.8} />
        ))}
        {[36, 72, 108, 144, 180].map((y) => (
          <Line key={`hy-${y}`} x1={0} y1={y} x2={360} y2={y} stroke="#CBD5E1" strokeWidth={0.8} />
        ))}

        {/* Planned primary green corridor */}
        <Path
          d="M 42 178 Q 125 130 182 108 T 318 44"
          fill="none"
          stroke={Colors.primary}
          strokeWidth={5}
          strokeLinecap="round"
        />

        {/* Secondary corridor / deviation path */}
        {mode === 'carpool' ? (
          <Path
            d="M 118 138 Q 170 165 230 92"
            fill="none"
            stroke={Colors.ecoTeal}
            strokeWidth={4}
            strokeDasharray="6 4"
            strokeLinecap="round"
          />
        ) : (
          <Path
            d="M 182 108 Q 232 95 282 126"
            fill="none"
            stroke={alertActive ? Colors.alertRed : Colors.commuteBlue}
            strokeWidth={3.5}
            strokeDasharray="5 4"
            strokeLinecap="round"
          />
        )}

        {/* Origin, live vehicle, and destination nodes */}
        <Circle cx={42} cy={178} r={7} fill={Colors.primary} stroke="#FFFFFF" strokeWidth={2.5} />
        <Circle
          cx={182}
          cy={108}
          r={11}
          fill={alertActive ? Colors.alertRed : mode === 'carpool' ? Colors.ecoTeal : Colors.primary}
          stroke="#FFFFFF"
          strokeWidth={2.5}
        />
        <Circle cx={318} cy={44} r={7.5} fill={Colors.dark} stroke="#FFFFFF" strokeWidth={2.5} />
      </Svg>

      <View style={styles.driverPill}>
        <Text style={styles.driverPillText}>{driverLabel}</Text>
      </View>

      <View style={styles.destPill}>
        <Text style={styles.destPillText}>🏁 {secondaryLabel}</Text>
      </View>
    </View>
  );
}

const styles = StyleSheet.create({
  container: {
    width: '100%',
    backgroundColor: '#EEF2F6',
    borderRadius: 18,
    overflow: 'hidden',
    borderWidth: 1,
    borderColor: '#E2E8F0',
    position: 'relative',
  },
  driverPill: {
    position: 'absolute',
    top: '46%',
    alignSelf: 'center',
    backgroundColor: 'rgba(20, 27, 43, 0.92)',
    paddingHorizontal: 10,
    paddingVertical: 4,
    borderRadius: 999,
  },
  driverPillText: {
    color: '#FFFFFF',
    fontSize: 10,
    fontWeight: '800',
  },
  destPill: {
    position: 'absolute',
    top: 12,
    right: 12,
    backgroundColor: 'rgba(255,255,255,0.95)',
    paddingHorizontal: 8,
    paddingVertical: 4,
    borderRadius: 8,
    borderWidth: 1,
    borderColor: '#E2E8F0',
  },
  destPillText: {
    color: Colors.dark,
    fontSize: 10,
    fontWeight: '800',
  },
});
