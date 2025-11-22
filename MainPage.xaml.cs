using System;
using System.IO;
using Microsoft.Maui.Controls;
using MHikeApp.Models;
using MHikeApp.Data;

namespace MHikeApp
{
    public partial class MainPage : ContentPage
    {
        public MainPage()
        {
            InitializeComponent();
        }

        protected override async void OnAppearing()
        {
            base.OnAppearing();
            listView.ItemsSource = await App.Database.GetHikesAsync();
        }

        async void OnAddHikeClicked(object sender, EventArgs e)
        {
            await Navigation.PushAsync(new HikeEntryPage
            {
                BindingContext = new Hike()
            });
        }

        async void OnListViewItemSelected(object sender, SelectedItemChangedEventArgs e)
        {
            if (e.SelectedItem != null)
            {
                await Navigation.PushAsync(new HikeEntryPage
                {
                    BindingContext = e.SelectedItem as Hike
                });
            }
        }
    }
}
