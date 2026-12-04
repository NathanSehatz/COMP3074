import React, { useState } from 'react';
import {
  View,
  Text,
  Pressable,
  Modal,
  StyleSheet,
} from 'react-native';
import {
  SafeAreaProvider,
  SafeAreaView,
} from 'react-native-safe-area-context';
import { StatusBar } from 'expo-status-bar';

import MainScreen from './src/screens/MainScreen';
import AboutScreen from './src/screens/AboutScreen';

export default function App() {
  const [screen, setScreen] = useState('Main');
  const [drawerOpen, setDrawerOpen] = useState(false);

  const navigate = (name) => {
    setScreen(name);
    setDrawerOpen(false);
  };

  return (
    <SafeAreaProvider>
      <SafeAreaView style={styles.container}>
        <StatusBar style="light" />

        <View style={styles.header}>
          <Pressable
            style={styles.menuButton}
            onPress={() => setDrawerOpen(true)}
            accessibilityLabel="Open navigation drawer"
          >
            <Text style={styles.menuIcon}>☰</Text>
          </Pressable>

          <Text style={styles.headerTitle}>
            {screen === 'Main' ? 'Pay Calculator' : 'About'}
          </Text>
        </View>

        <View
          style={[
            styles.screen,
            screen !== 'Main' && styles.hidden,
          ]}
        >
          <MainScreen />
        </View>

        {screen === 'About' && (
          <View style={styles.screen}>
            <AboutScreen navigation={{ navigate }} />
          </View>
        )}

        <Modal
          visible={drawerOpen}
          transparent={true}
          animationType="fade"
          onRequestClose={() => setDrawerOpen(false)}
        >
          <View style={styles.modalContainer}>
            <View style={styles.drawer}>
              <Text style={styles.drawerTitle}>Menu</Text>

              <Pressable
                style={[
                  styles.drawerItem,
                  screen === 'Main' && styles.activeItem,
                ]}
                onPress={() => navigate('Main')}
              >
                <Text style={styles.drawerText}>
                  Pay Calculator
                </Text>
              </Pressable>

              <Pressable
                style={[
                  styles.drawerItem,
                  screen === 'About' && styles.activeItem,
                ]}
                onPress={() => navigate('About')}
              >
                <Text style={styles.drawerText}>About</Text>
              </Pressable>
            </View>

            <Pressable
              style={styles.overlay}
              onPress={() => setDrawerOpen(false)}
              accessibilityLabel="Close navigation drawer"
            />
          </View>
        </Modal>
      </SafeAreaView>
    </SafeAreaProvider>
  );
}

const styles = StyleSheet.create({
  container: {
    flex: 1,
    backgroundColor: '#1E293B',
  },
  header: {
    height: 56,
    flexDirection: 'row',
    alignItems: 'center',
    backgroundColor: '#1E293B',
    paddingHorizontal: 16,
  },
  menuButton: {
    padding: 8,
    marginRight: 16,
  },
  menuIcon: {
    fontSize: 26,
    color: '#FFFFFF',
  },
  headerTitle: {
    fontSize: 20,
    fontWeight: '600',
    color: '#FFFFFF',
  },
  screen: {
    flex: 1,
    backgroundColor: '#F1F5F9',
  },
  hidden: {
    display: 'none',
  },
  modalContainer: {
    flex: 1,
    flexDirection: 'row',
    backgroundColor: 'rgba(0, 0, 0, 0.45)',
  },
  drawer: {
    width: '75%',
    maxWidth: 280,
    backgroundColor: '#FFFFFF',
    paddingTop: 40,
    paddingHorizontal: 16,
  },
  drawerTitle: {
    fontSize: 24,
    fontWeight: 'bold',
    color: '#1E293B',
    marginBottom: 24,
    paddingHorizontal: 12,
  },
  drawerItem: {
    padding: 16,
    borderRadius: 8,
    marginBottom: 8,
  },
  activeItem: {
    backgroundColor: '#DBEAFE',
  },
  drawerText: {
    fontSize: 16,
    fontWeight: '500',
    color: '#1E293B',
  },
  overlay: {
    flex: 1,
  },
});