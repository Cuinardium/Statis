// Fallback for using MaterialIcons on Android and web.

import MaterialIcons from '@expo/vector-icons/MaterialIcons';
import { SymbolWeight, SymbolViewProps } from 'expo-symbols';
import { ComponentProps } from 'react';
import { OpaqueColorValue, type StyleProp, type TextStyle } from 'react-native';

type IconMapping = Record<SymbolViewProps['name'], ComponentProps<typeof MaterialIcons>['name']>;
type IconSymbolName = keyof typeof MAPPING;

/**
 * Add your SF Symbols to Material Icons mappings here.
 * - see Material Icons in the [Icons Directory](https://icons.expo.fyi).
 * - see SF Symbols in the [SF Symbols](https://developer.apple.com/sf-symbols/) app.
 */
const MAPPING = {
  'house.fill': 'home',
  'paperplane.fill': 'send',
  'chevron.left.forwardslash.chevron.right': 'code',
  'chevron.left': 'chevron-left',
  'chevron.right': 'chevron-right',
  'plus': 'add',
  'person.fill':'person',
  'building.2.fill': 'business',
  'pencil': 'edit',
  'xmark': 'close',
  'checkmark':'check',
  'chevron.up': 'keyboard-arrow-up',
  'chevron.down': 'keyboard-arrow-down',
  'figure.handball.circle.fill': 'sports-handball',
  'line.3.horizontal.decrease': 'sort',
  'checkmark.circle':'playlist-add',
  'minus.circle':'remove-circle-outline',
  'arrow.right':'arrow-forward',
  'arrow.up':'arrow-upward',
  'hands.and.sparkles' : 'front-hand',
  'location' : 'location-on',
  'trash': 'delete',
  'chart.bar.fill': 'leaderboard',
  'rectangle.3.group':'groups',
  'person.2.slash.fill':'group-off',
  'person.2.fill':'people',
  'exclamationmark.circle.fill': 'error',
  'lock.rotation':'lock-reset',
  'iphone.and.arrow.right.inward':'login',
  'iphone.and.arrow.right.outward':'logout',
  'figure.run':'directions-run',
  'list.bullet':'list',
  'pause.fill':'pause',
  'play.fill':'play-arrow',
  'shield.fill':'shield',
  'dot.scope':'my-location',
  'rectangle.portrait.on.rectangle.portrait':'content-copy',
  'hand.thumbsdown.fill':'thumb-down',
  'hand.thumbsup.fill':'thumb-up',
  'envelope.fill':'mail',
  'calendar':'calendar-today',
  'eye.fill':'remove-red-eye'
} as IconMapping;

/**
 * An icon component that uses native SF Symbols on iOS, and Material Icons on Android and web.
 * This ensures a consistent look across platforms, and optimal resource usage.
 * Icon `name`s are based on SF Symbols and require manual mapping to Material Icons.
 */
export function IconSymbol({
  name,
  size = 24,
  color,
  style,
}: {
  name: IconSymbolName;
  size?: number;
  color: string | OpaqueColorValue;
  style?: StyleProp<TextStyle>;
  weight?: SymbolWeight;
}) {
  return <MaterialIcons color={color} size={size} name={MAPPING[name]} style={style} />;
}
