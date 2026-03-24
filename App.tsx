import React, {useEffect, useState} from 'react';
import {
  Button,
  PermissionsAndroid,
  Platform,
  SafeAreaView,
  StatusBar,
  StyleSheet,
  Text,
  View,
  requireNativeComponent,
} from 'react-native';

const AndroidCameraPreview = requireNativeComponent('CameraPreviewView');

function App() {
  const [hasCameraPermission, setHasCameraPermission] = useState(false);
  const [isPermissionChecked, setIsPermissionChecked] = useState(false);
  const [isCameraOpen, setIsCameraOpen] = useState(false);

  useEffect(() => {
    const requestPermissionOnLaunch = async () => {
      if (Platform.OS !== 'android') {
        setHasCameraPermission(true);
        setIsPermissionChecked(true);
        return;
      }

      const granted = await PermissionsAndroid.request(
        PermissionsAndroid.PERMISSIONS.CAMERA,
        {
          title: 'Camera Permission',
          message: 'Camera access is needed to show the preview.',
          buttonPositive: 'OK',
        },
      );

      setHasCameraPermission(granted === PermissionsAndroid.RESULTS.GRANTED);
      setIsPermissionChecked(true);
    };

    requestPermissionOnLaunch();
  }, []);

  const showCamera = () => {
    if (hasCameraPermission) {
      setIsCameraOpen(true);
    }
  };

  return (
    <SafeAreaView style={styles.screen}>
      <StatusBar barStyle="dark-content" />
      <View style={styles.content}>
        <Text style={styles.title}>Camera Preview App</Text>
        <Button
          title="Open Camera"
          onPress={showCamera}
          disabled={!hasCameraPermission || !isPermissionChecked}
        />
        <View style={styles.buttonSpacer} />
        {!isPermissionChecked ? (
          <Text style={styles.message}>Checking camera permission...</Text>
        ) : null}
        {isPermissionChecked && !hasCameraPermission ? (
          <Text style={styles.message}>Camera permission denied.</Text>
        ) : null}
      </View>

      {isCameraOpen && hasCameraPermission ? (
  <View style={styles.previewContainer}>
    <AndroidCameraPreview
      style={{width: '100%', height: '100%'}}
    />
  </View>
) : null}
    </SafeAreaView>
  );
}

const styles = StyleSheet.create({
  screen: {
    flex: 1,
    backgroundColor: '#ffffff',
  },
  content: {
    padding: 16,
  },
  title: {
    fontSize: 20,
    fontWeight: '600',
    marginBottom: 12,
  },
  buttonSpacer: {
    height: 12,
  },
  message: {
    fontSize: 14,
    color: '#333333',
    marginTop: 12,
  },
  previewContainer: {
  flex: 1,
  margin: 16,
  borderRadius: 12,
  overflow: 'hidden',
  backgroundColor: '#ff0000',
  minHeight: 300,
},
preview: {
  width: '100%',
  height: '100%',
},
});

export default App;