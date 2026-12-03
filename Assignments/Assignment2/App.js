import 'react-native-gesture-handler';
import React from 'react';
import { NavigationContainer } from '@react-navigation/native';
import { createDrawerNavigator } from '@react-navigation/drawer';
import { GestureHandlerRootView } from 'react-native-gesture-handler';

import MainScreen from './src/screens/MainScreen';
import AboutScreen from './src/screens/AboutScreen';

const Drawer = createDrawerNavigator();

export default function App() {
  return (
    <GestureHandlerRootView style={{ flex: 1 }}>
      <NavigationContainer>
        <Drawer.Navigator
          initialRouteName="Main"
          screenOptions={{
            headerStyle: {
              backgroundColor: '#1E293B',
            },
            headerTintColor: '#FFFFFF',
            drawerActiveTintColor: '#2563EB',
            drawerActiveBackgroundColor: '#DBEAFE',
          }}
        >
          <Drawer.Screen
            name="Main"
            component={MainScreen}
            options={{ title: 'Pay Calculator' }}
          />
          <Drawer.Screen
            name="About"
            component={AboutScreen}
          />
        </Drawer.Navigator>
      </NavigationContainer>
    </GestureHandlerRootView>
  );
}