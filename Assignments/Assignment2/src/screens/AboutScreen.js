import React from 'react';
import {
  View,
  Text,
  Pressable,
  StyleSheet,
} from 'react-native';

export default function AboutScreen({ navigation }) {
  return (
    <View style={styles.container}>
      <View style={styles.card}>
        <Text style={styles.heading}>About</Text>
        <Text style={styles.subtitle}>Pay Calculator</Text>

        <View style={styles.divider} />

        <Text style={styles.label}>Student Name</Text>
        <Text style={styles.value}>Nathan Sehatzadeh</Text>

        <Text style={styles.label}>Student ID</Text>
        <Text style={styles.value}>101609906</Text>

        <Text style={styles.label}>Course</Text>
        <Text style={styles.value}>COMP3074</Text>

        <Text style={styles.label}>Assignment</Text>
        <Text style={styles.value}>Assignment 2</Text>

        <Pressable
          style={styles.button}
          onPress={() => navigation.navigate('Main')}
        >
          <Text style={styles.buttonText}>Back to Calculator</Text>
        </Pressable>
      </View>
    </View>
  );
}

const styles = StyleSheet.create({
  container: {
    flex: 1,
    backgroundColor: '#F1F5F9',
    padding: 20,
  },
  card: {
    backgroundColor: '#FFFFFF',
    padding: 24,
    borderRadius: 14,
    elevation: 2,
  },
  heading: {
    fontSize: 28,
    fontWeight: 'bold',
    color: '#1E293B',
  },
  subtitle: {
    fontSize: 16,
    color: '#64748B',
    marginTop: 6,
  },
  divider: {
    height: 1,
    backgroundColor: '#E2E8F0',
    marginVertical: 22,
  },
  label: {
    fontSize: 14,
    color: '#64748B',
    marginBottom: 5,
  },
  value: {
    fontSize: 18,
    fontWeight: '600',
    color: '#1E293B',
    marginBottom: 20,
  },
  button: {
    backgroundColor: '#2563EB',
    padding: 15,
    borderRadius: 8,
    alignItems: 'center',
    marginTop: 8,
  },
  buttonText: {
    color: '#FFFFFF',
    fontSize: 16,
    fontWeight: 'bold',
  },
});
