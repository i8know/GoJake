import React from 'react';
import { StyleSheet, Text, View } from 'react-native';
import Svg, { Circle, Line, Path, Rect } from 'react-native-svg';
import { Colors, Fonts } from '../theme/tokens';

interface RouteVectorMapProps {
  mode: 'booking' | 'gosafe' | 'guardian' | 'carpool' | 'tracking';
  alertActive?: boolean;
  topLeftBadge?: string;
  topRightBadge?: string;
  driverLabel?: string;
  secondaryLabel?: string;
  bottomPill?: string;
  height?: number;
}

export function RouteVectorMap({
  mode,
  alertActive = false,
  topLeftBadge,
  topRightBadge,
  driverLabel = 'B 1482 SKR • 38 km/jam',
  secondaryLabel = 'SCBD & Equity Tower',
  bottomPill,
  height = 225,
}: RouteVectorMapProps) {
  return (
    <View style={[styles.container, { height }]}>
      <Svg width="100%" height="100%" viewBox="0 0 360 225" preserveAspectRatio="none">
        {/* Soft Jakarta urban map backdrop */}
        <Rect width="360" height="225" fill="#E6EEF8" />
        {/* Green park blocks */}
        <Rect x="20" y="135" width="66" height="44" rx="12" fill="#D4F1DC" />
        <Rect x="242" y="116" width="84" height="58" rx="14" fill="#D4F1DC" />
        <Rect x="128" y="22" width="54" height="32" rx="10" fill="#DCEBD8" />

        {/* Arterial road network */}
        <Path d="M 0 112 L 360 95" stroke="#FFFFFF" strokeWidth={7} />
        <Path d="M 102 0 L 122 225" stroke="#FFFFFF" strokeWidth={6} />
        <Path d="M 232 0 L 210 225" stroke="#FFFFFF" strokeWidth={6} />
        {[40, 80, 160, 200, 280, 320].map((x) => (
          <Line key={`v-${x}`} x1={x} y1={0} x2={x} y2={225} stroke="#F8FAFC" strokeWidth={2} />
        ))}
        {[45, 155, 195].map((y) => (
          <Line key={`h-${y}`} x1={0} y1={y} x2={360} y2={y} stroke="#F8FAFC" strokeWidth={2} />
        ))}

        {/* Primary Gojek Green Route */}
        <Path
          d="M 48 184 Q 112 142 178 112 T 308 52"
          fill="none"
          stroke={Colors.primary}
          strokeWidth={6}
          strokeLinecap="round"
        />

        {/* Secondary Carpool / Deviation Path */}
        {mode === 'carpool' || mode === 'tracking' ? (
          <Path
            d="M 118 142 Q 168 164 234 94"
            fill="none"
            stroke={Colors.ecoTealBright}
            strokeWidth={4}
            strokeDasharray="6 4"
            strokeLinecap="round"
          />
        ) : alertActive ? (
          <Path
            d="M 178 112 Q 232 98 286 132"
            fill="none"
            stroke={Colors.alertRedBright}
            strokeWidth={4}
            strokeDasharray="6 4"
            strokeLinecap="round"
          />
        ) : null}

        {/* Origin & Vehicle & Destination markers */}
        <Circle cx={48} cy={184} r={8} fill={Colors.primary} stroke="#FFFFFF" strokeWidth={3} />
        <Circle
          cx={178}
          cy={112}
          r={16}
          fill={alertActive ? 'rgba(238,39,55,0.22)' : 'rgba(0,170,19,0.2)'}
        />
        <Circle
          cx={178}
          cy={112}
          r={10}
          fill={alertActive ? Colors.alertRed : Colors.primary}
          stroke="#FFFFFF"
          strokeWidth={2.5}
        />
        <Circle cx={308} cy={52} r={8.5} fill={Colors.alertRed} stroke="#FFFFFF" strokeWidth={2.5} />
      </Svg>

      {topLeftBadge && (
        <View style={styles.topLeftPill}>
          <View style={styles.greenDot} />
          <Text style={styles.topLeftText}>{topLeftBadge}</Text>
        </View>
      )}

      {topRightBadge && (
        <View style={[styles.topRightPill, alertActive && styles.topRightAlert]}>
          <Text style={[styles.topRightText, alertActive && { color: '#FFFFFF' }]}>
            {topRightBadge}
          </Text>
        </View>
      )}

      <View style={styles.driverPill}>
        <Text style={styles.driverPillText}>{driverLabel}</Text>
      </View>

      <View style={styles.destPill}>
        <Text style={styles.destPillText}>{secondaryLabel}</Text>
      </View>

      {bottomPill && (
        <View style={styles.bottomPill}>
          <Text style={styles.bottomPillText}>{bottomPill}</Text>
        </View>
      )}
    </View>
  );
}

const styles = StyleSheet.create({
  container: {
    width: '100%',
    backgroundColor: '#E6EEF8',
    borderRadius: 18,
    overflow: 'hidden',
    position: 'relative',
  },
  topLeftPill: {
    position: 'absolute',
    top: 10,
    left: 10,
    flexDirection: 'row',
    alignItems: 'center',
    gap: 6,
    backgroundColor: 'rgba(255,255,255,0.96)',
    paddingHorizontal: 10,
    paddingVertical: 6,
    borderRadius: 999,
  },
  greenDot: {
    width: 7,
    height: 7,
    borderRadius: 4,
    backgroundColor: Colors.primary,
  },
  topLeftText: {
    color: Colors.dark,
    fontSize: 10,
    fontFamily: Fonts.headingBold,
  },
  topRightPill: {
    position: 'absolute',
    top: 10,
    right: 10,
    backgroundColor: 'rgba(255,255,255,0.96)',
    paddingHorizontal: 10,
    paddingVertical: 6,
    borderRadius: 999,
  },
  topRightAlert: {
    backgroundColor: Colors.alertRed,
  },
  topRightText: {
    color: Colors.dark,
    fontSize: 10,
    fontFamily: Fonts.headingExtraBold,
  },
  driverPill: {
    position: 'absolute',
    top: '54%',
    alignSelf: 'center',
    backgroundColor: Colors.inverseSurface,
    paddingHorizontal: 10,
    paddingVertical: 4,
    borderRadius: 999,
  },
  driverPillText: {
    color: '#FFFFFF',
    fontSize: 10,
    fontFamily: Fonts.headingBold,
  },
  destPill: {
    position: 'absolute',
    top: 46,
    right: 14,
    backgroundColor: 'rgba(255,255,255,0.96)',
    paddingHorizontal: 9,
    paddingVertical: 4,
    borderRadius: 10,
  },
  destPillText: {
    color: Colors.dark,
    fontSize: 10,
    fontFamily: Fonts.headingBold,
  },
  bottomPill: {
    position: 'absolute',
    bottom: 10,
    left: 10,
    right: 10,
    backgroundColor: 'rgba(255,255,255,0.96)',
    paddingHorizontal: 12,
    paddingVertical: 7,
    borderRadius: 12,
  },
  bottomPillText: {
    color: Colors.dark,
    fontSize: 10,
    fontFamily: Fonts.headingSemiBold,
  },
});
