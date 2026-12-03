import React, { useState } from 'react';
import {
  View,
  Text,
  TextInput,
  Pressable,
  ScrollView,
  StyleSheet,
  Keyboard,
} from 'react-native';

export default function MainScreen() {
  const [hours, setHours] = useState('');
  const [hourlyRate, setHourlyRate] = useState('');
  const [taxRate, setTaxRate] = useState('');
  const [results, setResults] = useState(null);
  const [error, setError] = useState('');

  const calculatePay = () => {
    const h = Number(hours);
    const r = Number(hourlyRate);
    const t = Number(taxRate);

    if (
      hours.trim() === '' ||
      hourlyRate.trim() === '' ||
      taxRate.trim() === '' ||
      !Number.isFinite(h) ||
      !Number.isFinite(r) ||
      !Number.isFinite(t) ||
      h < 0 ||
      r < 0 ||
      t < 0 ||
      t > 100
    ) {
      setError('Please enter valid hours, hourly rate and tax rate (0–100%).');
      setResults(null);
      return;
    }

    const pay = Math.min(h, 40) * r;
    const overtimePay = Math.max(h - 40, 0) * r * 1.5;
    const totalPay = pay + overtimePay;
    const tax = pay * (t / 100);

    setResults({ pay, overtimePay, totalPay, tax });
    setError('');
    Keyboard.dismiss();
  };

  const reset = () => {
    setHours('');
    setHourlyRate('');
    setTaxRate('');
    setResults(null);
    setError('');
  };

  return (
    <ScrollView
      style={styles.container}
      contentContainerStyle={styles.content}
      keyboardShouldPersistTaps="handled"
    >
      <Text style={styles.heading}>Pay Calculator</Text>
      <Text style={styles.subtitle}>
        Calculate your regular pay, overtime and tax.
      </Text>

      <View style={styles.card}>
        <Text style={styles.label}>Hours Worked</Text>
        <TextInput
          style={styles.input}
          placeholder="e.g. 45"
          keyboardType="decimal-pad"
          value={hours}
          onChangeText={setHours}
        />

        <Text style={styles.label}>Hourly Rate ($)</Text>
        <TextInput
          style={styles.input}
          placeholder="e.g. 20"
          keyboardType="decimal-pad"
          value={hourlyRate}
          onChangeText={setHourlyRate}
        />

        <Text style={styles.label}>Tax Rate (%)</Text>
        <TextInput
          style={styles.input}
          placeholder="e.g. 15"
          keyboardType="decimal-pad"
          value={taxRate}
          onChangeText={setTaxRate}
        />

        {error !== '' && (
          <Text style={styles.error}>{error}</Text>
        )}

        <Pressable style={styles.button} onPress={calculatePay}>
          <Text style={styles.buttonText}>Calculate Pay</Text>
        </Pressable>

        <Pressable style={styles.resetButton} onPress={reset}>
          <Text style={styles.resetText}>Reset</Text>
        </Pressable>
      </View>

      {results && (
        <View style={styles.card}>
          <Text style={styles.resultHeading}>Pay Breakdown</Text>

          <View style={styles.resultRow}>
            <Text style={styles.resultLabel}>Regular Pay</Text>
            <Text style={styles.amount}>
              ${results.pay.toFixed(2)}
            </Text>
          </View>

          <View style={styles.resultRow}>
            <Text style={styles.resultLabel}>Overtime Pay</Text>
            <Text style={styles.amount}>
              ${results.overtimePay.toFixed(2)}
            </Text>
          </View>

          <View style={styles.totalRow}>
            <Text style={styles.totalLabel}>Total Pay</Text>
            <Text style={styles.totalAmount}>
              ${results.totalPay.toFixed(2)}
            </Text>
          </View>

          <View style={styles.resultRow}>
            <Text style={styles.resultLabel}>Tax</Text>
            <Text style={styles.amount}>
              ${results.tax.toFixed(2)}
            </Text>
          </View>
        </View>
      )}
    </ScrollView>
  );
}

const styles = StyleSheet.create({
  container: {
    flex: 1,
    backgroundColor: '#F1F5F9',
  },
  content: {
    padding: 20,
    paddingBottom: 40,
  },
  heading: {
    fontSize: 28,
    fontWeight: 'bold',
    color: '#1E293B',
    marginBottom: 6,
  },
  subtitle: {
    fontSize: 15,
    color: '#64748B',
    marginBottom: 24,
  },
  card: {
    backgroundColor: '#FFFFFF',
    padding: 20,
    borderRadius: 14,
    marginBottom: 20,
    elevation: 2,
  },
  label: {
    fontSize: 15,
    fontWeight: '600',
    color: '#334155',
    marginBottom: 8,
  },
  input: {
    borderWidth: 1,
    borderColor: '#CBD5E1',
    borderRadius: 8,
    padding: 12,
    fontSize: 16,
    color: '#1E293B',
    backgroundColor: '#F8FAFC',
    marginBottom: 18,
  },
  button: {
    backgroundColor: '#2563EB',
    padding: 15,
    borderRadius: 8,
    alignItems: 'center',
    marginTop: 4,
  },
  buttonText: {
    color: '#FFFFFF',
    fontSize: 16,
    fontWeight: 'bold',
  },
  resetButton: {
    padding: 13,
    alignItems: 'center',
    marginTop: 8,
  },
  resetText: {
    color: '#64748B',
    fontSize: 15,
    fontWeight: '600',
  },
  error: {
    color: '#DC2626',
    marginBottom: 12,
    fontSize: 14,
  },
  resultHeading: {
    fontSize: 20,
    fontWeight: 'bold',
    color: '#1E293B',
    marginBottom: 15,
  },
  resultRow: {
    flexDirection: 'row',
    justifyContent: 'space-between',
    paddingVertical: 12,
  },
  resultLabel: {
    fontSize: 16,
    color: '#475569',
  },
  amount: {
    fontSize: 16,
    fontWeight: '600',
    color: '#1E293B',
  },
  totalRow: {
    flexDirection: 'row',
    justifyContent: 'space-between',
    backgroundColor: '#DBEAFE',
    padding: 14,
    borderRadius: 8,
    marginVertical: 8,
  },
  totalLabel: {
    fontSize: 17,
    fontWeight: 'bold',
    color: '#1D4ED8',
  },
  totalAmount: {
    fontSize: 17,
    fontWeight: 'bold',
    color: '#1D4ED8',
  },
});
